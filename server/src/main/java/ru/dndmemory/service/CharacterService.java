package ru.dndmemory.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dndmemory.domain.entity.CharacterImpl;
import ru.dndmemory.domain.entity.CharacterImpl;
import ru.dndmemory.domain.ObjectType;
import ru.dndmemory.repo.CampaignRepository;
import ru.dndmemory.repo.CharacterRepository;
import ru.dndmemory.repo.GameEntityRepository;
import ru.dndmemory.repo.MemberRepository;
import ru.dndmemory.security.PermissionService;
import ru.dndmemory.web.dto.CharacterDtos;

import java.util.Locale;
import java.util.UUID;

/** Персонаж (НПС): поиск идёт ещё и по расе с коротким описанием. */
@Service
public class CharacterService extends AbstractObjectService<CharacterImpl, CharacterDtos.CharacterDto> {

    private final CharacterRepository characterRepository;
    private final CampaignDictionaryService dictionaryService;
    private final CardTemplateService cardTemplateService;

    public CharacterService(CharacterRepository characterRepository,
                            CampaignRepository campaignRepository,
                            MemberRepository memberRepository,
                            PermissionService permissionService,
                            ChangeRecorder changeRecorder,
                            ObjectIndexService objectIndexService,
                            ConflictRecorder conflictRecorder,
                            ObjectMapper objectMapper,
                       CampaignDictionaryService dictionaryService,
                       CardTemplateService cardTemplateService) {
        super(campaignRepository, memberRepository, permissionService, changeRecorder,
                objectIndexService, conflictRecorder, objectMapper);
        this.characterRepository = characterRepository;
        this.dictionaryService = dictionaryService;
        this.cardTemplateService = cardTemplateService;
    }

    @Override
    public ObjectType objectType() {
        return ObjectType.CHARACTER;
    }

    @Override
    protected GameEntityRepository<CharacterImpl> repository() {
        return characterRepository;
    }

    @Override
    protected CharacterImpl newEntity() {
        return new CharacterImpl();
    }

    @Override
    protected String entityLabel() {
        return "Персонаж";
    }

    @Transactional
    public CharacterDtos.CharacterDto create(UUID campaignId, UUID userId, CharacterDtos.CreateCharacterRequest request) {
        return create(campaignId, userId, nonNull(request), request.getId());
    }

    @Transactional
    public CharacterDtos.CharacterDto update(UUID campaignId, UUID characterId, UUID userId,
                                             CharacterDtos.UpdateCharacterRequest request, Long ifMatchRevision) {
        return update(campaignId, characterId, userId, nonNull(request), ifMatchRevision);
    }

    @Override
    protected boolean matchesQuery(CharacterImpl entity, String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        return contains(entity.getName(), q)
                || contains(entity.getDescription(), q)
                || contains(entity.getRace(), q)
                || contains(entity.getShortDescription(), q);
    }

    @Override
    protected CharacterDtos.CharacterDto toDto(CharacterImpl character, ObjectIndexService.ObjectContext context) {
        return CharacterDtos.CharacterDto.builder()
                .id(character.getId())
                .campaignId(character.getCampaignId())
                .name(character.getName())
                .description(character.getDescription())
                .files(filesOf(character))
                .imageFileId(character.getImageFileId())
                .avatarFileId(character.getAvatarFileId())
                .links(objectIndexService.links(context, character.getDescription(), character.getShortDescription()))
                .createdBy(character.getCreatedBy())
                .createdByName(context.userName(character.getCreatedBy()))
                .updatedBy(character.getUpdatedBy())
                .updatedByName(context.userName(character.getUpdatedBy()))
                .revision(character.getRevision())
                .createdAt(character.getCreatedAt())
                .updatedAt(character.getUpdatedAt())
                .hasGmNote(character.getGmNote() != null && !character.getGmNote().isBlank())
                .gmNote(context.gmNoteVisible() ? character.getGmNote() : null)
                .deleted(character.isDeleted())
                .race(character.getRace())
                .klass(character.getKlass())
                .gender(character.getGender())
                .alive(character.getAlive())
                .cardTemplateId(cardTemplate("CHARACTER", character))
                .shortDescription(character.getShortDescription())
                .build();
    }

    private java.util.UUID cardTemplate(String type, CharacterImpl character) {
        java.util.Map<String, Object> fields = new java.util.HashMap<>();
        fields.put("type", type);
        fields.put("name", character.getName());
        fields.put("race", character.getRace());
        fields.put("klass", character.getKlass());
        fields.put("gender", character.getGender());
        fields.put("alive", character.getAlive());
        ru.dndmemory.domain.entity.CardTemplate template = cardTemplateService.match(type, "LIST", fields);
        return template == null ? null : template.getId();
    }

    @Override
    protected void applyPayload(CharacterImpl character, JsonNode payload) {
        applyFiles(character, payload);
        if (payload == null) {
            return;
        }
        if (payload.hasNonNull("name")) {
            character.setName(payload.get("name").asText());
        }
        if (payload.has("gmNote") && payload.get("gmNote").isTextual()) {
            character.setGmNote(text(payload.get("gmNote")));
        }
        if (payload.has("description")) {
            character.setDescription(text(payload.get("description")));
        }
        if (payload.has("imageFileId")) {
            character.setImageFileId(uuidOrNull(payload.get("imageFileId")));
        }
        if (payload.has("avatarFileId")) {
            character.setAvatarFileId(uuidOrNull(payload.get("avatarFileId")));
        }
        if (payload.has("race")) {
            character.setRace(text(payload.get("race")));
            if (character.getRace() != null
                    && !dictionaryService.isEnabled(character.getCampaignId(), CampaignDictionaryService.RACE, character.getRace())) {
                character.setRace("Неизвестно");
            }
        }
        if (payload.has("klass")) {
            character.setKlass(text(payload.get("klass")));
        }
        if (payload.has("gender")) {
            character.setGender(gender(payload.get("gender")));
        }
        if (payload.has("lifeStatus") && !payload.has("alive")) {
            String life = text(payload.get("lifeStatus"));
            character.setAlive("alive".equals(life) ? Boolean.TRUE
                    : ("dead".equals(life) ? Boolean.FALSE : null));
        }
        if (payload.has("alive")) {
            com.fasterxml.jackson.databind.JsonNode alive = payload.get("alive");
            character.setAlive(alive == null || alive.isNull() ? null : alive.asBoolean());
        }
        if (payload.has("shortDescription")) {
            character.setShortDescription(text(payload.get("shortDescription")));
        }
    }
}
