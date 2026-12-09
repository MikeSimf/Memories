package ru.dndmemory.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dndmemory.domain.entity.ItemImpl;
import ru.dndmemory.domain.entity.ItemImpl;
import ru.dndmemory.domain.ObjectType;
import ru.dndmemory.repo.CampaignRepository;
import ru.dndmemory.repo.GameEntityRepository;
import ru.dndmemory.repo.ItemRepository;
import ru.dndmemory.repo.MemberRepository;
import ru.dndmemory.security.PermissionService;
import ru.dndmemory.web.ApiException;
import ru.dndmemory.web.dto.ItemDtos;

import java.util.UUID;

/** Предмет: владелец «как написано в мире» и необязательная ссылка на героя или персонажа. */
@Service
public class ItemService extends AbstractObjectService<ItemImpl, ItemDtos.ItemDto> {

    private final ItemRepository itemRepository;
    private final CampaignDictionaryService dictionaryService;
    private final CardTemplateService cardTemplateService;

    public ItemService(ItemRepository itemRepository,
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
        this.itemRepository = itemRepository;
        this.dictionaryService = dictionaryService;
        this.cardTemplateService = cardTemplateService;
    }

    @Override
    public ObjectType objectType() {
        return ObjectType.ITEM;
    }

    @Override
    protected GameEntityRepository<ItemImpl> repository() {
        return itemRepository;
    }

    @Override
    protected ItemImpl newEntity() {
        return new ItemImpl();
    }

    @Override
    protected String entityLabel() {
        return "Предмет";
    }

    @Transactional
    public ItemDtos.ItemDto create(UUID campaignId, UUID userId, ItemDtos.CreateItemRequest request) {
        return create(campaignId, userId, nonNull(request), request.getId());
    }

    @Transactional
    public ItemDtos.ItemDto update(UUID campaignId, UUID itemId, UUID userId,
                                   ItemDtos.UpdateItemRequest request, Long ifMatchRevision) {
        return update(campaignId, itemId, userId, nonNull(request), ifMatchRevision);
    }

    /** Ссылка максимум на одного владельца: либо герой, либо персонаж. */
    @Override
    protected void validate(ItemImpl item) {
        if (item.getOwnerHeroId() != null && item.getOwnerCharacterId() != null) {
            throw ApiException.validation("Укажите владельца — героя или персонажа, но не обоих сразу");
        }
    }

    @Override
    protected ItemDtos.ItemDto toDto(ItemImpl item, ObjectIndexService.ObjectContext context) {
        return ItemDtos.ItemDto.builder()
                .id(item.getId())
                .campaignId(item.getCampaignId())
                .name(item.getName())
                .description(item.getDescription())
                .files(filesOf(item))
                .imageFileId(item.getImageFileId())
                .avatarFileId(item.getAvatarFileId())
                .itemType(item.getItemType())
                .intact(item.isIntact())
                .links(objectIndexService.links(context, item.getDescription()))
                .createdBy(item.getCreatedBy())
                .createdByName(context.userName(item.getCreatedBy()))
                .updatedBy(item.getUpdatedBy())
                .updatedByName(context.userName(item.getUpdatedBy()))
                .revision(item.getRevision())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .hasGmNote(item.getGmNote() != null && !item.getGmNote().isBlank())
                .gmNote(context.gmNoteVisible() ? item.getGmNote() : null)
                .deleted(item.isDeleted())
                .ownerName(item.getOwnerName())
                .ownerHeroId(item.getOwnerHeroId())
                .ownerHeroName(context.nameOf(item.getOwnerHeroId()))
                .ownerCharacterId(item.getOwnerCharacterId())
                .ownerCharacterName(context.nameOf(item.getOwnerCharacterId()))
                .magic(item.getMagic())
                .hasSetting(item.isHasSetting())
                .configuredHeroId(item.getConfiguredHeroId())
                .cardTemplateId(cardTemplate("ITEM", item))
                .build();
    }

    private java.util.UUID cardTemplate(String type, ItemImpl item) {
        java.util.Map<String, Object> fields = new java.util.HashMap<>();
        fields.put("type", type);
        fields.put("name", item.getName());
        fields.put("itemType", item.getItemType());
        fields.put("magic", item.getMagic());
        fields.put("hasSetting", item.isHasSetting());
        ru.dndmemory.domain.entity.CardTemplate template = cardTemplateService.match(type, "LIST", fields);
        return template == null ? null : template.getId();
    }

    @Override
    protected void applyPayload(ItemImpl item, JsonNode payload) {
        applyFiles(item, payload);
        if (payload == null) {
            return;
        }
        if (payload.hasNonNull("name")) {
            item.setName(payload.get("name").asText());
        }
        if (payload.has("intact")) item.setIntact(payload.get("intact").asBoolean(true));
        if (payload.has("itemType")) {
            item.setItemType(text(payload.get("itemType")));
            if (item.getItemType() != null
                    && !dictionaryService.isEnabled(item.getCampaignId(), CampaignDictionaryService.ITEM_TYPE, item.getItemType())) {
                item.setItemType("Неизвестно");
            }
        }
        if (payload.has("gmNote") && payload.get("gmNote").isTextual()) {
            item.setGmNote(text(payload.get("gmNote")));
        }
        if (payload.has("description")) {
            item.setDescription(text(payload.get("description")));
        }
        if (payload.has("imageFileId")) {
            item.setImageFileId(uuidOrNull(payload.get("imageFileId")));
        }
        if (payload.has("avatarFileId")) {
            item.setAvatarFileId(uuidOrNull(payload.get("avatarFileId")));
        }
        if (payload.has("ownerName")) {
            item.setOwnerName(text(payload.get("ownerName")));
        }
        if (payload.has("ownerHeroId")) {
            item.setOwnerHeroId(uuidOrNull(payload.get("ownerHeroId")));
        }
        if (payload.has("ownerCharacterId")) {
            item.setOwnerCharacterId(uuidOrNull(payload.get("ownerCharacterId")));
        }
        if (payload.has("magic")) {
            com.fasterxml.jackson.databind.JsonNode magic = payload.get("magic");
            item.setMagic(magic == null || magic.isNull() ? null : magic.asBoolean());
        }
        if (payload.has("hasSetting")) {
            com.fasterxml.jackson.databind.JsonNode has = payload.get("hasSetting");
            item.setHasSetting(has != null && !has.isNull() && has.asBoolean());
        }
        if (payload.has("configuredHeroId")) {
            item.setConfiguredHeroId(uuidOrNull(payload.get("configuredHeroId")));
        }
    }
}
