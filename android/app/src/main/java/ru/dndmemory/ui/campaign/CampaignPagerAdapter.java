package ru.dndmemory.ui.campaign;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import ru.dndmemory.data.model.EntityType;
import ru.dndmemory.ui.entity.EntityListFragment;
import ru.dndmemory.ui.material.MaterialsFragment;

/**
 * Четыре вкладки кампании: Персонажи (герои и НПС вместе), Локации, Предметы, Материалы.
 * Пересказы и Участники — отдельные экраны из меню шапки.
 */
public class CampaignPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_COUNT = 9;

    public CampaignPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return EntityListFragment.newInstance(EntityType.LOCATION.name());
            case 2:
                return EntityListFragment.newInstance(EntityType.ITEM.name());
            case 3:
                return EntityListFragment.newInstance(EntityType.HERO.name());
            case 4:
                return new ru.dndmemory.ui.retelling.RetellingListFragment();
            case 5:
                return new MaterialsFragment();
            case 6:
                return CampaignSectionFragment.newInstance(CampaignSectionFragment.MODE_CHRONICLES);
            case 7:
                return CampaignSectionFragment.newInstance(CampaignSectionFragment.MODE_QUESTS);
            case 8:
                return CampaignSectionFragment.newInstance(CampaignSectionFragment.MODE_MAPS);
            case 0:
            default:
                return EntityListFragment.newInstance(EntityType.CHARACTER.name());
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}
