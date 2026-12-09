package ru.dndmemory.domain.extender;

import javax.persistence.Column;
import java.util.UUID;

/** Сущность принадлежит кампании. */
public interface CampaignOwned {
    @Column(name = "campaign_id", nullable = false)
    UUID getCampaignId();
    void setCampaignId(UUID campaignId);
}
