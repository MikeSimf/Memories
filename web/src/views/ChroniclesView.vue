<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { chroniclesApi, errorMessage, type ChronicleDto } from '@/api'
import EmptyState from '@/components/EmptyState.vue'
import { useCampaignStore } from '@/stores/campaign'
import { todayIso } from '@/utils/datetime'

const route = useRoute()
const router = useRouter()
const campaign = useCampaignStore()
const campaignId = computed(() => String(route.params.campaignId ?? ''))
const chronicles = ref<ChronicleDto[]>([])
const loading = ref(true)
const error = ref<string | null>(null)

const name = ref('')
const date = ref('')
const description = ref('')

async function load(): Promise<void> {
  loading.value = true
  error.value = null
  try {
    chronicles.value = await chroniclesApi.list(campaignId.value)
  } catch (caught) {
    error.value = errorMessage(caught)
  } finally {
    loading.value = false
  }
}

function chronicleDate(value: string | null): string {
  if (!value) return 'без даты'
  const [year, month, day] = value.slice(0, 10).split('-')
  return `${day}.${month}.${year}`
}



async function remove(item: ChronicleDto): Promise<void> {
  if (!confirm(`Удалить хронику «${item.name}»?`)) return
  try {
    await chroniclesApi.remove(campaignId.value, item.id)
    await load()
  } catch (caught) {
    error.value = errorMessage(caught)
  }
}

onMounted(load)
</script>

<template>
  <section class="stack">
    <div class="row row--between">
      <h2 style="margin: 0">Хроника</h2>
      <button v-if="campaign.canCreate('LOCATION')" class="btn btn--primary btn--sm" type="button" @click="router.push({ name: 'campaign-chronicle-new', params: { campaignId } })">+ Хроника</button>
    </div>



    <p v-if="error" class="notice notice--danger">{{ error }}</p>
    <div v-if="loading" class="loading"><span class="spinner" /> Загружаем хроники…</div>
    <EmptyState v-else-if="chronicles.length === 0" title="Хроник пока нет" hint="Создайте хронику сессии, привяжите к ней пересказы и точки на картах." />

    <div v-else class="stack">
      <article v-for="item in chronicles" :key="item.id" class="card row row--between chronicle-row">
        <div class="stack" style="gap: .2rem">
          <strong>{{ item.name }}</strong>
          <span v-if="item.description" class="chronicle-row__desc">{{ item.description }}</span>
          <span class="faint">{{ chronicleDate(item.date) }}</span>
        </div>
        <div class="row chronicle-row__marks">
          <span :title="item.retellings.length > 0 ? 'есть истории' : 'нет историй'">📖 {{ item.retellings.length }}</span>
          <span :title="item.points.length > 0 ? 'есть координаты' : 'нет координат'">📍 {{ item.points.length }}</span>
          <RouterLink class="btn btn--sm" :to="{ name: 'campaign-chronicle', params: { campaignId, chronicleId: item.id } }">Открыть</RouterLink>
          <button class="btn btn--danger btn--sm" type="button" @click="remove(item)">Удалить</button>
        </div>
      </article>
    </div>


  </section>
</template>
