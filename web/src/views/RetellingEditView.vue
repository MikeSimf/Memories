<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { chroniclesApi, errorMessage, type ChronicleDto } from '@/api'
import type { ObjectClass } from '@/api/types'
import EmptyState from '@/components/EmptyState.vue'
import EntityPicker from '@/components/EntityPicker.vue'
import ArticleBody from '@/components/ArticleBody.vue'
import ArticleEditor from '@/components/ArticleEditor.vue'
import { useCampaignStore } from '@/stores/campaign'
import { useUiStore } from '@/stores/ui'
import { todayIso } from '@/utils/datetime'
import { emptyRetellingForm, type RetellingFormValues } from '@/types/forms'

const route = useRoute()
const router = useRouter()
const campaign = useCampaignStore()
const ui = useUiStore()

const AUTHOR_CLASSES: ObjectClass[] = ['HERO']

const retellingId = computed(() =>
  typeof route.params.retellingId === 'string' ? route.params.retellingId : '',
)

/** Режим экрана: новый история, черновик или публикация. */
const mode = computed<'new' | 'draft' | 'published'>(() => {
  if (!retellingId.value) return 'new'
  if (campaign.draftById(retellingId.value)) return 'draft'
  if (campaign.retellingById(retellingId.value)) return 'published'
  return 'new'
})

const form = ref<RetellingFormValues>(emptyRetellingForm())
const saving = ref(false)
const showPreview = ref(false)
const chronicles = ref<ChronicleDto[]>([])
const chronicleQuery = ref('')
const chronicleFocused = ref(false)

const chronicleMatches = computed(() => {
  const query = chronicleQuery.value.trim().toLocaleLowerCase('ru')
  if (query.length < 3) return []
  return chronicles.value
    .filter((chronicle) => chronicle.name.toLocaleLowerCase('ru').includes(query))
    .sort((a, b) => b.name.localeCompare(a.name, 'ru'))
})
const visibleChronicles = computed(() => chronicleMatches.value.slice(0, 5))
const hasMoreChronicles = computed(() => chronicleMatches.value.length > 5)

function chooseChronicle(chronicle: ChronicleDto): void {
  form.value.chronicleId = chronicle.id
  form.value.sessionDate = chronicle.date
  chronicleQuery.value = chronicle.name
  chronicleFocused.value = false
}

function blurChronicle(): void {
  window.setTimeout(() => { chronicleFocused.value = false }, 150)
}

function onChronicleInput(): void {
  form.value.chronicleId = null
  form.value.sessionDate = null
  chronicleFocused.value = true
}

function fillForm(): void {
  if (mode.value === 'new') {
    form.value = emptyRetellingForm()
    chronicleQuery.value = ''
    return
  }
  const source =
    mode.value === 'draft'
      ? campaign.draftById(retellingId.value)
      : campaign.retellingById(retellingId.value)
  if (source) {
    form.value = campaign.retellingFormValues(source)
    chronicleQuery.value = chronicles.value.find((chronicle) => chronicle.id === form.value.chronicleId)?.name ?? ''
  }
}

watch([mode, retellingId], fillForm, { immediate: true })

onMounted(async () => {
  try { chronicles.value = await chroniclesApi.list(campaign.campaignId ?? '') } catch { chronicles.value = [] }
  if (form.value.chronicleId) chronicleQuery.value = chronicles.value.find((chronicle) => chronicle.id === form.value.chronicleId)?.name ?? chronicleQuery.value
})

const canWrite = computed(() => campaign.canWriteRetellings)
/** Автор выбирается свободно: историю может отправить любой игрок. */
const canChooseAuthor = computed(() => true)
const ownHeroName = computed(() => {
  const id = campaign.linkedHeroId
  return id ? campaign.objectName(id) : null
})

function back(): void {
  if (retellingId.value) {
    void router.push({
      name: 'retelling-detail',
      params: { campaignId: campaign.campaignId, retellingId: retellingId.value },
    })
    return
  }
  void router.push({
    name: 'campaign-retellings',
    params: { campaignId: campaign.campaignId },
  })
}

async function saveDraft(): Promise<void> {
  saving.value = true
  try {
    const id = await campaign.saveDraft(retellingId.value || null, form.value)
    ui.pushToast('info', 'Черновик сохранён только на устройстве')
    await router.replace({
      name: 'retelling-detail',
      params: { campaignId: campaign.campaignId, retellingId: id },
    })
  } catch (caught) {
    ui.pushToast('error', errorMessage(caught))
  } finally {
    saving.value = false
  }
}

async function publish(): Promise<void> {
  if (form.value.title.trim() === '') {
    ui.pushToast('warning', 'Укажите название истории')
    return
  }
  saving.value = true
  try {
    let id: string
    if (mode.value === 'draft' && retellingId.value) {
      id = await campaign.publishDraft(retellingId.value, form.value)
    } else if (mode.value === 'published' && retellingId.value) {
      const updated = await campaign.updatePublishedRetelling(retellingId.value, form.value)
      id = updated?.id ?? retellingId.value
    } else {
      id = await campaign.createPublishedRetelling(form.value)
    }
    ui.pushToast('success', 'История опубликован и уйдёт на сервер при синхронизации')
    await router.replace({
      name: 'retelling-detail',
      params: { campaignId: campaign.campaignId, retellingId: id },
    })
  } catch (caught) {
    ui.pushToast('error', errorMessage(caught))
  } finally {
    saving.value = false
  }
}

async function savePublished(): Promise<void> {
  if (!retellingId.value) return
  saving.value = true
  try {
    await campaign.updatePublishedRetelling(retellingId.value, form.value)
    ui.pushToast('success', 'Изменения сохранены на устройстве')
    await router.push({
      name: 'retelling-detail',
      params: { campaignId: campaign.campaignId, retellingId: retellingId.value },
    })
  } catch (caught) {
    ui.pushToast('error', errorMessage(caught))
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="stack">
    <div class="page-header">
      <div class="page-header__titles">
        <h1>
          {{
            mode === 'new'
              ? 'Новый история'
              : mode === 'draft'
                ? 'Черновик истории'
                : 'Правка истории'
          }}
        </h1>
        <div class="page-header__subtitle">
          <template v-if="mode === 'published'">
            История опубликован: правки уйдут на сервер при синхронизации.
          </template>
          <template v-else>
            Черновик хранится только на этом устройстве и не отправляется на сервер, пока вы не
            нажмёте «Опубликовать».
          </template>
        </div>
      </div>
    </div>

    <EmptyState
      v-if="!canWrite"
      title="Недостаточно прав"
      hint="Создавать и править истории могут участники с правом retelling.write."
    >
      <button class="btn" type="button" @click="back">Назад</button>
    </EmptyState>

    <form v-else class="card stack" @submit.prevent="mode === 'published' ? savePublished() : publish()">
      <div class="field">
        <label class="field__label" for="retelling-title">Название</label>
        <input
          id="retelling-title"
          v-model="form.title"
          class="input"
          type="text"
          required
        />
      </div>

      <div class="row" style="align-items: flex-end">
        <div class="field" style="flex: 0 0 320px; position: relative">
          <label class="field__label" for="retelling-chronicle">Хроника</label>
          <input
            id="retelling-chronicle"
            v-model="chronicleQuery"
            class="input"
            type="text"
            autocomplete="off"
            placeholder="начните вводить название"
            @input="onChronicleInput"
            @focus="chronicleFocused = true"
            @blur="blurChronicle"
          />
          <div v-if="chronicleFocused && chronicleQuery.trim().length >= 3" class="chronicle-suggest">
            <button v-for="chronicle in visibleChronicles" :key="chronicle.id" class="chronicle-suggest__item" type="button" @mousedown.prevent="chooseChronicle(chronicle)">
              <span>{{ chronicle.name }}</span>
              <span class="faint">{{ chronicle.date ?? '' }}</span>
            </button>
            <div v-if="hasMoreChronicles" class="chronicle-suggest__more">…</div>
            <div v-if="chronicleMatches.length === 0" class="chronicle-suggest__more">Ничего не найдено</div>
          </div>
          <span v-if="form.chronicleId" class="field__hint">Дата сессии: {{ form.sessionDate }}</span>
        </div>
        <div class="field" style="flex: 1; min-width: 220px">
          <label class="field__label" for="retelling-author">От лица кого</label>
          <EntityPicker
            v-if="canChooseAuthor"
            :model-value="form.authorEntityId"
            :classes="AUTHOR_CLASSES"
            empty-label="— от лица мастера —"
            @update:model-value="form.authorEntityId = $event"
          />
          <div v-else class="faint">
            {{ ownHeroName || 'Нет привязанного героя' }}
          </div>
          <span v-if="canChooseAuthor" class="field__hint">
            Владелец и мастер могут выбрать любого героя или мастера.
          </span>
        </div>
      </div>

      <div class="field">
        <div class="row row--between">
          <label class="field__label" for="retelling-body">Текст</label>
          <button class="btn btn--ghost btn--sm" type="button" @click="showPreview = !showPreview">
            {{ showPreview ? 'Скрыть предпросмотр' : 'Предпросмотр' }}
          </button>
        </div>
        <ArticleEditor v-model="form.body" />
        <div v-if="showPreview" class="preview-box">
          <ArticleBody v-if="form.body.trim()" :html="form.body" />
          <span v-else class="faint">Пусто</span>
        </div>
      </div>

      <div class="row row--end">
        <button class="btn" type="button" :disabled="saving" @click="back">Отмена</button>
        <button
          v-if="mode !== 'published'"
          class="btn"
          type="button"
          :disabled="saving || form.title.trim() === ''"
          @click="saveDraft"
        >
          Сохранить черновик
        </button>
        <button
          v-if="mode === 'published'"
          class="btn btn--primary"
          type="submit"
          :disabled="saving || form.title.trim() === ''"
        >
          <span v-if="saving" class="spinner" aria-hidden="true" />
          Сохранить
        </button>
        <button
          v-else
          class="btn btn--primary"
          type="submit"
          :disabled="saving || form.title.trim() === ''"
        >
          <span v-if="saving" class="spinner" aria-hidden="true" />
          Опубликовать
        </button>
      </div>
    </form>
  </div>
</template>
