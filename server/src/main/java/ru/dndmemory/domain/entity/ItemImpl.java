package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import java.util.UUID;
import java.time.Instant;

@Entity(name = Item.ENTITY_NAME)
@Table(name = Item.TABLE_NAME)
@Access(AccessType.FIELD)
public class ItemImpl implements Item {

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(nullable = false)
    private long revision;

    @Column(nullable = false)
    private boolean deleted;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "jsonb")
    private String files;

    @Column(name = "image_file_id")
    private UUID imageFileId;

    @Column(name = "avatar_file_id")
    private UUID avatarFileId;

    @Id
    private UUID id;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "gm_note", columnDefinition = "text")
    private String gmNote;

    @Column(name = "item_type", length = 40)
    private String itemType;

    @Column(name = "owner_name")
    private String ownerName;

    @Column(name = "owner_hero_id")
    private UUID ownerHeroId;

    @Column(name = "owner_character_id")
    private UUID ownerCharacterId;

    private Boolean magic;

    @Column(name = "has_setting", nullable = false)
    private boolean hasSetting = false;

    @Column(name = "configured_hero_id")
    private UUID configuredHeroId;

    @Column(nullable = false)
    private boolean intact = true;

    public ItemImpl() {
    }

    @Override
    public UUID getCampaignId() {
        return campaignId;
    }

    @Override
    public void setCampaignId(UUID value) {
        this.campaignId = value;
    }

    @Override
    public UUID getCreatedBy() {
        return createdBy;
    }

    @Override
    public void setCreatedBy(UUID value) {
        this.createdBy = value;
    }

    @Override
    public UUID getUpdatedBy() {
        return updatedBy;
    }

    @Override
    public void setUpdatedBy(UUID value) {
        this.updatedBy = value;
    }

    @Override
    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public void setCreatedAt(Instant value) {
        this.createdAt = value;
    }

    @Override
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public void setUpdatedAt(Instant value) {
        this.updatedAt = value;
    }

    @Override
    public long getRevision() {
        return revision;
    }

    @Override
    public void setRevision(long value) {
        this.revision = value;
    }

    @Override
    public boolean isDeleted() {
        return deleted;
    }

    @Override
    public void setDeleted(boolean value) {
        this.deleted = value;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String value) {
        this.name = value;
    }

    @Override
    public String getFiles() {
        return files;
    }

    @Override
    public void setFiles(String value) {
        this.files = value;
    }

    @Override
    public UUID getImageFileId() {
        return imageFileId;
    }

    @Override
    public void setImageFileId(UUID value) {
        this.imageFileId = value;
    }

    @Override
    public UUID getAvatarFileId() {
        return avatarFileId;
    }

    @Override
    public void setAvatarFileId(UUID value) {
        this.avatarFileId = value;
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public void setId(UUID value) {
        this.id = value;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void setDescription(String value) {
        this.description = value;
    }

    @Override
    public String getGmNote() {
        return gmNote;
    }

    @Override
    public void setGmNote(String value) {
        this.gmNote = value;
    }

    @Override
    public String getItemType() {
        return itemType;
    }

    @Override
    public void setItemType(String value) {
        this.itemType = value;
    }

    @Override
    public String getOwnerName() {
        return ownerName;
    }

    @Override
    public void setOwnerName(String value) {
        this.ownerName = value;
    }

    @Override
    public UUID getOwnerHeroId() {
        return ownerHeroId;
    }

    @Override
    public void setOwnerHeroId(UUID value) {
        this.ownerHeroId = value;
    }

    @Override
    public UUID getOwnerCharacterId() {
        return ownerCharacterId;
    }

    @Override
    public void setOwnerCharacterId(UUID value) {
        this.ownerCharacterId = value;
    }

    @Override
    public Boolean getMagic() {
        return magic;
    }

    @Override
    public void setMagic(Boolean value) {
        this.magic = value;
    }

    @Override
    public boolean isHasSetting() {
        return hasSetting;
    }

    @Override
    public void setHasSetting(boolean value) {
        this.hasSetting = value;
    }

    @Override
    public UUID getConfiguredHeroId() {
        return configuredHeroId;
    }

    @Override
    public void setConfiguredHeroId(UUID value) {
        this.configuredHeroId = value;
    }

    @Override
    public boolean isIntact() {
        return intact;
    }

    @Override
    public void setIntact(boolean value) {
        this.intact = value;
    }
}
