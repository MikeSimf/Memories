package ru.dndmemory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dndmemory.domain.entity.Campaign;
import ru.dndmemory.domain.entity.CampaignImpl;
import ru.dndmemory.domain.ChangeOp;
import ru.dndmemory.domain.entity.Member;
import ru.dndmemory.domain.entity.MemberImpl;
import ru.dndmemory.domain.ObjectType;
import ru.dndmemory.domain.entity.Retelling;
import ru.dndmemory.domain.entity.RetellingImpl;
import ru.dndmemory.domain.RetellingStatus;
import ru.dndmemory.repo.CampaignRepository;
import ru.dndmemory.repo.RetellingRepository;
import ru.dndmemory.repo.UserRepository;
import ru.dndmemory.security.PermissionService;
import ru.dndmemory.security.Permissions;
import ru.dndmemory.web.ApiException;
import ru.dndmemory.web.dto.LinkDto;
import ru.dndmemory.web.dto.RetellingDtos;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Пересказы сессий. Ссылки {@code [[Имя]]} разрешаются по всем четырём классам
 * справочника, поэтому имена берутся из общего индекса кампании.
 */
@Service
@RequiredArgsConstructor
public class RetellingService {

    private final RetellingRepository retellingRepository;
    private final CampaignRepository campaignRepository;
    private final UserRepository userRepository;
    private final PermissionService permissionService;
    private final ObjectIndexService objectIndexService;
    private final ChangeRecorder changeRecorder;
    private final DtoMapper dtoMapper;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    @Transactional(readOnly = true)
    public List<RetellingDtos.RetellingDto> list(UUID campaignId, UUID userId, String query, UUID authorEntityId) {
        permissionService.requireMember(campaignId, userId);
        ObjectIndexService.ObjectContext context = objectIndexService.context(campaignId);
        List<RetellingImpl> retellings = retellingRepository
                .findAllByCampaignIdAndDeletedFalseOrderByCreatedAtDesc(campaignId);
        Map<UUID, String> userNames = userNames(retellings);
        Map<UUID, ChronicleRef> chronicles = chronicles(retellings.stream().map(Retelling::getChronicleId).collect(java.util.stream.Collectors.toSet()));
        List<RetellingDtos.RetellingDto> result = new ArrayList<>();
        for (Retelling retelling : retellings) {
            if (authorEntityId != null && !authorEntityId.equals(retelling.getAuthorEntityId())) {
                continue;
            }
            if (query != null && !query.trim().isEmpty() && !matches(retelling, query)) {
                continue;
            }
            result.add(toDto(retelling, context, userNames, chronicles));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public RetellingDtos.RetellingDto get(UUID campaignId, UUID retellingId, UUID userId) {
        permissionService.requireMember(campaignId, userId);
        Retelling retelling = require(campaignId, retellingId);
        return toDto(retelling, objectIndexService.context(campaignId),
                userNames(Collections.singletonList(retelling)));
    }

    @Transactional
    public RetellingDtos.RetellingDto create(UUID campaignId, UUID userId, RetellingDtos.CreateRetellingRequest request) {
        Member member = permissionService.requireMember(campaignId, userId);
        permissionService.require(member, Permissions.RETELLING_WRITE);
        rejectDraft(request.getStatus());
        Campaign campaign = campaignRepository.findForUpdate(campaignId)
                .orElseThrow(() -> ApiException.notFound("Кампания"));

        UUID clientId = request.getClientId() != null ? request.getClientId()
                : (request.getId() != null ? request.getId() : UUID.randomUUID());
        Retelling existing = retellingRepository.findByCampaignIdAndClientId(campaignId, clientId).orElse(null);
        Retelling retelling = existing != null ? existing : new RetellingImpl();
        if (existing == null) {
            retelling.setId(request.getId() != null ? request.getId() : UUID.randomUUID());
            retelling.setClientId(clientId);
            retelling.setCampaignId(campaignId);
            retelling.setCreatedBy(userId);
            retelling.setCreatedAt(Instant.now());
        }
        retelling.setTitle(request.getTitle().trim());
        retelling.setBody(request.getBody());
        retelling.setAuthorEntityId(request.getAuthorEntityId());
        retelling.setChronicleId(request.getChronicleId());
        retelling.setStatus(RetellingStatus.PUBLISHED);
        retelling.setUpdatedBy(userId);
        retelling.setUpdatedAt(Instant.now());
        retelling.setDeleted(false);
        retelling.setRevision(campaign.getRevision() + 1);
        retellingRepository.save((RetellingImpl) retelling);

        RetellingDtos.RetellingDto dto = toDto(retelling, objectIndexService.context(campaignId),
                userNames(Collections.singletonList(retelling)));
        changeRecorder.record(campaign, ObjectType.RETELLING, retelling.getId(), ChangeOp.UPSERT, dto,
                userId, null, null);
        return dto;
    }

    @Transactional
    public RetellingDtos.RetellingDto update(UUID campaignId, UUID retellingId, UUID userId,
                                             RetellingDtos.UpdateRetellingRequest request) {
        Member member = permissionService.requireMember(campaignId, userId);
        Retelling retelling = require(campaignId, retellingId);
        requireEditRight(member, retelling, userId);
        rejectDraft(request.getStatus());
        Campaign campaign = campaignRepository.findForUpdate(campaignId)
                .orElseThrow(() -> ApiException.notFound("Кампания"));

        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            retelling.setTitle(request.getTitle().trim());
        }
        if (request.getBody() != null) {
            retelling.setBody(request.getBody());
        }
        if (request.getAuthorEntityId() != null) {
            retelling.setAuthorEntityId(request.getAuthorEntityId());
        }
        if (request.getChronicleId() != null) {
            retelling.setChronicleId(request.getChronicleId());
        }
        retelling.setUpdatedBy(userId);
        retelling.setUpdatedAt(Instant.now());
        retelling.setRevision(campaign.getRevision() + 1);
        retellingRepository.save((RetellingImpl) retelling);

        RetellingDtos.RetellingDto dto = toDto(retelling, objectIndexService.context(campaignId),
                userNames(Collections.singletonList(retelling)));
        changeRecorder.record(campaign, ObjectType.RETELLING, retelling.getId(), ChangeOp.UPSERT, dto,
                userId, null, null);
        return dto;
    }

    @Transactional
    public void delete(UUID campaignId, UUID retellingId, UUID userId) {
        Member member = permissionService.requireMember(campaignId, userId);
        Retelling retelling = require(campaignId, retellingId);
        requireEditRight(member, retelling, userId);
        Campaign campaign = campaignRepository.findForUpdate(campaignId)
                .orElseThrow(() -> ApiException.notFound("Кампания"));
        retelling.setDeleted(true);
        retelling.setUpdatedBy(userId);
        retelling.setUpdatedAt(Instant.now());
        retelling.setRevision(campaign.getRevision() + 1);
        retellingRepository.save((RetellingImpl) retelling);
        changeRecorder.record(campaign, ObjectType.RETELLING, retelling.getId(), ChangeOp.DELETE,
                changeRecorder.tombstone(retelling.getId(), ObjectType.RETELLING,
                        retelling.getRevision(), retelling.getUpdatedAt()),
                userId, null, null);
    }

    @Transactional(readOnly = true)
    public Retelling require(UUID campaignId, UUID retellingId) {
        return retellingRepository.findByIdAndCampaignId(retellingId, campaignId)
                .orElseThrow(() -> ApiException.notFound("Пересказ"));
    }

    /** Автор правит свою историю, владелец и мастер — любую. */
    public void requireEditRight(Member member, Retelling retelling, UUID userId) {
        if (isManager(member)) {
            return;
        }
        if (!retelling.getCreatedBy().equals(userId)) {
            throw ApiException.forbidden("Историю может править только её автор");
        }
        permissionService.require(member, Permissions.RETELLING_WRITE_OWN);
    }

    private ChronicleRef chronicle(UUID id) {
        if (id == null) return null;
        return jdbc.query("select name, session_date from chronicles where id = ? and deleted = false",
                rs -> rs.next() ? new ChronicleRef(rs.getString("name"),
                        rs.getDate("session_date") == null ? null : rs.getDate("session_date").toLocalDate()) : null,
                id);
    }

    private static final class ChronicleRef {
        final String name;
        final java.time.LocalDate date;
        ChronicleRef(String name, java.time.LocalDate date) { this.name = name; this.date = date; }
    }

    private boolean isManager(Member member) {
        return permissionService.permissionSet(member).contains(Permissions.CAMPAIGN_MANAGE);
    }

    public RetellingDtos.RetellingDto toDto(Retelling retelling, ObjectIndexService.ObjectContext context,
                                            Map<UUID, String> userNames) {
        return toDto(retelling, context, userNames, chronicles(Collections.singleton(retelling.getChronicleId())));
    }

    public RetellingDtos.RetellingDto toDto(Retelling retelling, ObjectIndexService.ObjectContext context,
                                            Map<UUID, String> userNames, Map<UUID, ChronicleRef> chronicles) {
        List<LinkDto> links = objectIndexService.links(context, retelling.getBody());
        ChronicleRef chronicle = chronicles.get(retelling.getChronicleId());
        return dtoMapper.toRetelling(retelling, links, userNames, context.nameOf(retelling.getAuthorEntityId()),
                chronicle == null ? null : chronicle.name, chronicle == null ? null : chronicle.date);
    }

    private Map<UUID, ChronicleRef> chronicles(java.util.Collection<UUID> ids) {
        Map<UUID, ChronicleRef> result = new HashMap<>();
        List<UUID> present = ids.stream().filter(java.util.Objects::nonNull).distinct().collect(java.util.stream.Collectors.toList());
        if (present.isEmpty()) return result;
        String placeholders = present.stream().map(id -> "?").collect(java.util.stream.Collectors.joining(","));
        jdbc.query("select id, name, session_date from chronicles where deleted = false and id in (" + placeholders + ")",
                rs -> {
                    result.put(UUID.fromString(rs.getString("id")), new ChronicleRef(rs.getString("name"),
                            rs.getDate("session_date") == null ? null : rs.getDate("session_date").toLocalDate()));
                }, present.toArray());
        return result;
    }

    /** Имена авторов правок всех пересказов кампании. */
    @Transactional(readOnly = true)
    public Map<UUID, String> userNames(UUID campaignId) {
        return userNames(retellingRepository.findAllByCampaignIdAndDeletedFalseOrderByCreatedAtDesc(campaignId));
    }

    private Map<UUID, String> userNames(List<? extends Retelling> retellings) {
        Set<UUID> ids = new HashSet<>();
        for (Retelling retelling : retellings) {
            ids.add(retelling.getCreatedBy());
            ids.add(retelling.getUpdatedBy());
        }
        Map<UUID, String> names = new HashMap<>();
        if (!ids.isEmpty()) {
            userRepository.findAllById(ids).forEach(user -> names.put(user.getId(), user.getDisplayName()));
        }
        return names;
    }

    private void rejectDraft(RetellingStatus status) {
        if (status == RetellingStatus.DRAFT) {
            throw ApiException.draftNotSynced();
        }
    }

    private boolean matches(Retelling retelling, String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        return contains(retelling.getTitle(), q) || contains(retelling.getBody(), q);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }
}
