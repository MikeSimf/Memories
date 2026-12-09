package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import ru.dndmemory.domain.extender.GameEntity;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Герой партии. */
@Table(name = Hero.TABLE_NAME)
public interface Hero extends GameEntity {

    String ENTITY_NAME = "Hero";
    String TABLE_NAME = "heroes";

    @Column(length = 120)
    String getRace();
    void setRace(String race);

    @Column(length = 120)
    String getKlass();
    void setKlass(String klass);

    @Column(nullable = true)
    Boolean getAlive();
    void setAlive(Boolean alive);

    @DefaultValue("\"unknown\"")
    @Column(length = 16, nullable = false)
    String getGender();
    void setGender(String gender);

    @Column(length = 16)
    String getColor();
    void setColor(String color);

    @Column(name = "player_user_id")
    UUID getPlayerUserId();
    void setPlayerUserId(UUID playerUserId);

    @DefaultValue("10")
    int getStrength();
    void setStrength(int strength);

    @DefaultValue("10")
    int getDexterity();
    void setDexterity(int dexterity);

    @DefaultValue("10")
    int getConstitution();
    void setConstitution(int constitution);

    @DefaultValue("10")
    int getIntelligence();
    void setIntelligence(int intelligence);

    @DefaultValue("10")
    int getWisdom();
    void setWisdom(int wisdom);

    @DefaultValue("10")
    int getCharisma();
    void setCharisma(int charisma);

    Integer getPassivePerception();
    void setPassivePerception(Integer passivePerception);

    Integer getInitiative();
    void setInitiative(Integer initiative);

    Integer getSpeed();
    void setSpeed(Integer speed);

    Integer getArmorClass();
    void setArmorClass(Integer armorClass);

    Integer getMaxHp();
    void setMaxHp(Integer maxHp);

    Integer getInspiration();
    void setInspiration(Integer inspiration);

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "hero_titles", joinColumns = @JoinColumn(name = "hero_id"))
    @OrderColumn(name = "position")
    @Column(name = "title", length = 200)
    List<String> getTitles();
    void setTitles(List<String> titles);

    @Override
    default String matchKey() {
        return GameEntity.normalizePart(getName());
    }
}
