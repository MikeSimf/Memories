package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.FetchType;
import javax.persistence.CollectionTable;
import javax.persistence.JoinColumn;
import javax.persistence.OrderColumn;
import java.util.UUID;
import java.time.Instant;
import java.util.List;

@Entity(name = Hero.ENTITY_NAME)
@Table(name = Hero.TABLE_NAME)
@Access(AccessType.FIELD)
public class HeroImpl implements Hero {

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

    @Column(length = 120)
    private String race;

    @Column(length = 120)
    private String klass;

    @Column(nullable = true)
    private Boolean alive;

    @Column(length = 16, nullable = false)
    private String gender = "unknown";

    @Column(length = 16)
    private String color;

    @Column(name = "player_user_id")
    private UUID playerUserId;

    private int strength = 10;

    private int dexterity = 10;

    private int constitution = 10;

    private int intelligence = 10;

    private int wisdom = 10;

    private int charisma = 10;

    private Integer passivePerception;

    private Integer initiative;

    private Integer speed;

    private Integer armorClass;

    private Integer maxHp;

    private Integer inspiration;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "hero_titles", joinColumns = @JoinColumn(name = "hero_id"))
    @OrderColumn(name = "position")
    @Column(name = "title", length = 200)
    private List<String> titles = new java.util.ArrayList<>();

    public HeroImpl() {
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
    public String getRace() {
        return race;
    }

    @Override
    public void setRace(String value) {
        this.race = value;
    }

    @Override
    public String getKlass() {
        return klass;
    }

    @Override
    public void setKlass(String value) {
        this.klass = value;
    }

    @Override
    public Boolean getAlive() {
        return alive;
    }

    @Override
    public void setAlive(Boolean value) {
        this.alive = value;
    }

    @Override
    public String getGender() {
        return gender;
    }

    @Override
    public void setGender(String value) {
        this.gender = value;
    }

    @Override
    public String getColor() {
        return color;
    }

    @Override
    public void setColor(String value) {
        this.color = value;
    }

    @Override
    public UUID getPlayerUserId() {
        return playerUserId;
    }

    @Override
    public void setPlayerUserId(UUID value) {
        this.playerUserId = value;
    }

    @Override
    public int getStrength() {
        return strength;
    }

    @Override
    public void setStrength(int value) {
        this.strength = value;
    }

    @Override
    public int getDexterity() {
        return dexterity;
    }

    @Override
    public void setDexterity(int value) {
        this.dexterity = value;
    }

    @Override
    public int getConstitution() {
        return constitution;
    }

    @Override
    public void setConstitution(int value) {
        this.constitution = value;
    }

    @Override
    public int getIntelligence() {
        return intelligence;
    }

    @Override
    public void setIntelligence(int value) {
        this.intelligence = value;
    }

    @Override
    public int getWisdom() {
        return wisdom;
    }

    @Override
    public void setWisdom(int value) {
        this.wisdom = value;
    }

    @Override
    public int getCharisma() {
        return charisma;
    }

    @Override
    public void setCharisma(int value) {
        this.charisma = value;
    }

    @Override
    public Integer getPassivePerception() {
        return passivePerception;
    }

    @Override
    public void setPassivePerception(Integer value) {
        this.passivePerception = value;
    }

    @Override
    public Integer getInitiative() {
        return initiative;
    }

    @Override
    public void setInitiative(Integer value) {
        this.initiative = value;
    }

    @Override
    public Integer getSpeed() {
        return speed;
    }

    @Override
    public void setSpeed(Integer value) {
        this.speed = value;
    }

    @Override
    public Integer getArmorClass() {
        return armorClass;
    }

    @Override
    public void setArmorClass(Integer value) {
        this.armorClass = value;
    }

    @Override
    public Integer getMaxHp() {
        return maxHp;
    }

    @Override
    public void setMaxHp(Integer value) {
        this.maxHp = value;
    }

    @Override
    public Integer getInspiration() {
        return inspiration;
    }

    @Override
    public void setInspiration(Integer value) {
        this.inspiration = value;
    }

    @Override
    public List<String> getTitles() {
        return titles;
    }

    @Override
    public void setTitles(List<String> value) {
        this.titles = value;
    }
}
