<script setup lang="ts">
import type { Announcement } from '../../types/announcement';
import CategoryTag from './CategoryTag.vue';

defineProps<{ announcement: Announcement }>();
const emit = defineEmits<{ read: [id: number]; register: [id: number]; cancel: [id: number] }>();

function formatDateTime(dt: string | null | undefined): string {
  if (!dt) return '';
  return dt.replace('T', ' ').substring(0, 16);
}

function isRegistrationClosed(announcement: Announcement): boolean {
  if (!announcement.registrationDeadline) return false;
  return new Date(announcement.registrationDeadline).getTime() < Date.now();
}

function isFull(announcement: Announcement): boolean {
  if (!announcement.eventCapacity || !announcement.registeredCount) return false;
  return announcement.registeredCount >= announcement.eventCapacity;
}

function handleRegister(e: Event) {
  e.stopPropagation();
  emit('register', announcement.id);
}

function handleCancel(e: Event) {
  e.stopPropagation();
  emit('cancel', announcement.id);
}
</script>

<template>
  <article class="announcement-card" @click="$emit('read', announcement.id)">
    <div class="announcement-card__head">
      <CategoryTag :category="announcement.category" />
      <el-tag v-if="announcement.top" type="danger" effect="plain">置顶</el-tag>
    </div>
    <h3>{{ announcement.title }}</h3>
    <p>{{ announcement.content }}</p>

    <div v-if="announcement.category === 'event'" class="event-info">
      <div v-if="announcement.eventStartTime" class="event-info__item">
        <span class="event-info__label">活动时间</span>
        <span class="event-info__value">{{ formatDateTime(announcement.eventStartTime) }}</span>
      </div>
      <div v-if="announcement.eventLocation" class="event-info__item">
        <span class="event-info__label">活动地点</span>
        <span class="event-info__value">{{ announcement.eventLocation }}</span>
      </div>
      <div class="event-info__item">
        <span class="event-info__label">报名情况</span>
        <span class="event-info__value">
          {{ announcement.registeredCount ?? 0 }}
          <template v-if="announcement.eventCapacity"> / {{ announcement.eventCapacity }} 人</template>
          <template v-else> 人已报名</template>
        </span>
      </div>
      <div v-if="announcement.registrationDeadline" class="event-info__item">
        <span class="event-info__label">报名截止</span>
        <span class="event-info__value" :class="{ 'is-closed': isRegistrationClosed(announcement) }">
          {{ formatDateTime(announcement.registrationDeadline) }}
        </span>
      </div>
    </div>

    <div class="announcement-card__foot">
      <span class="meta">{{ announcement.publishAt }} · 已读 {{ announcement.readCount }}</span>
    </div>

    <div v-if="announcement.category === 'event'" class="event-actions-row">
      <div class="event-actions">
        <template v-if="announcement.userRegistered">
          <el-button type="info" size="small" @click="handleCancel">取消报名</el-button>
          <el-tag type="success" effect="light" size="small">已报名</el-tag>
        </template>
        <template v-else>
          <el-button
            type="primary"
            size="small"
            :disabled="isRegistrationClosed(announcement) || isFull(announcement)"
            @click="handleRegister"
          >
            {{ isFull(announcement) ? '已满员' : isRegistrationClosed(announcement) ? '已截止' : '立即报名' }}
          </el-button>
        </template>
      </div>
      <div class="event-extra">
        <slot name="extra"></slot>
      </div>
    </div>
  </article>
</template>

<style scoped>
.announcement-card {
  cursor: pointer;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid #dfe7d8;
  background: #fff;
  transition: box-shadow 0.2s;
}

.announcement-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.announcement-card__head {
  display: flex;
  justify-content: space-between;
}

.announcement-card h3 {
  margin: 12px 0 8px;
  font-size: 17px;
}

.announcement-card p {
  color: #3e4b44;
  line-height: 1.6;
}

.announcement-card__foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.announcement-card .meta {
  color: #778273;
  font-size: 13px;
}

.event-info {
  margin-top: 12px;
  padding: 12px;
  background: #f5f8f0;
  border-radius: 6px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px 20px;
}

.event-info__item {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 13px;
}

.event-info__label {
  color: #778273;
  font-size: 12px;
}

.event-info__value {
  color: #2c3a30;
  font-weight: 500;
}

.event-info__value.is-closed {
  color: #e74c3c;
}

.event-actions-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #dfe7d8;
}

.event-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.event-extra {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
