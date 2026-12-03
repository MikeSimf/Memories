<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { chroniclesApi, errorMessage } from '@/api'
import { todayIso } from '@/utils/datetime'

const route = useRoute()
const router = useRouter()
const campaignId = computed(() => String(route.params.campaignId ?? ''))
const chronicleId = computed(() => String(route.params.chronicleId ?? ''))
const editing = computed(() => Boolean(chronicleId.value))
const name = ref('')
const description = ref('')
const date = ref(todayIso())
const saving = ref(false)
const error = ref<string | null>(null)

async function save(): Promise<void> {
  if (name.value.trim() === '') {
    error.value = 'Укажите название хроники'
    return
  }
  saving.value = true
  error.value = null
  try {
    const body = { name: name.value.trim(), description: description.value.trim() || null, date: date.value || null }
    const saved = editing.value
      ? await chroniclesApi.update(campaignId.value, chronicleId.value, body)
      : await chroniclesApi.create(campaignId.value, body)
    await router.replace({ name: 'campaign-chronicle', params: { campaignId: campaignId.value, chronicleId: saved.id } })
  } catch (caught) {
    error.value = errorMessage(caught)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  if (!editing.value) return
  try {
    const item = await chroniclesApi.get(campaignId.value, chronicleId.value)
    name.value = item.name
    description.value = item.description ?? ''
    date.value = item.date ?? ''
  } catch (caught) {
    error.value = errorMessage(caught)
  }
})
</script>

<template>
  <section class="stack">
    <div class="row">
      <button class="btn btn--sm" type="button" @click="router.push({ name: 'campaign-chronicles', params: { campaignId } })">← К хроникам</button>
    </div>
    <h2 style="margin: 0">{{ editing ? 'Правка хроники' : 'Новая хроника' }}</h2>
    <p v-if="error" class="notice notice--danger">{{ error }}</p>
    <form class="card stack" @submit.prevent="save">
      <div class="field">
        <label class="field__label" for="chronicle-name">Название</label>
        <input id="chronicle-name" v-model="name" class="input" type="text" required />
      </div>
      <div class="field">
        <label class="field__label" for="chronicle-description">Описание</label>
        <textarea id="chronicle-description" v-model="description" class="textarea" rows="4" />
      </div>
      <div class="field">
        <label class="field__label" for="chronicle-date">Дата</label>
        <input id="chronicle-date" v-model="date" class="input" type="date" />
      </div>
      <div class="row">
        <button class="btn btn--primary" type="submit" :disabled="saving">Сохранить</button>
        <button class="btn" type="button" @click="router.push({ name: 'campaign-chronicles', params: { campaignId } })">Отмена</button>
      </div>
    </form>
  </section>
</template>
