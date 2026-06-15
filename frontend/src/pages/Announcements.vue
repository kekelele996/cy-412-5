<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import AnnouncementCard from '../components/common/AnnouncementCard.vue';
import EmptyState from '../components/common/EmptyState.vue';
import PermissionButton from '../components/common/PermissionButton.vue';
import {
  listAnnouncements,
  markAnnouncementRead,
  publishAnnouncement,
  registerEvent,
  cancelEventRegistration,
  listEventRegistrations,
  checkInEvent,
  exportEventSignInSheet,
} from '../api/announcement';
import { useAuth } from '../hooks/useAuth';
import { usePermission } from '../hooks/usePermission';
import type { Announcement, AnnouncementCategory, EventRegistration } from '../types/announcement';

const { currentUser } = useAuth();
const canManageEvent = usePermission('event:manage') as any;

const announcements = ref<Announcement[]>([]);
const form = reactive({
  title: '',
  content: '',
  category: 'notice' as AnnouncementCategory,
  top: false,
  eventCapacity: null as number | null,
  eventLocation: '',
  eventStartTime: '',
  registrationDeadline: '',
});

const registerDialogVisible = ref(false);
const currentEventId = ref<number | null>(null);
const registerForm = reactive({
  contactName: '',
  contactPhone: '',
  participants: 1 as number,
});

const registrationDialogVisible = ref(false);
const registrations = ref<EventRegistration[]>([]);
const viewingEventId = ref<number | null>(null);

async function fetchAnnouncements() {
  announcements.value = await listAnnouncements();
}

async function read(id: number) {
  await markAnnouncementRead(id);
  await fetchAnnouncements();
}

async function publish() {
  if (!form.title || !form.content) {
    ElMessage.warning('请填写公告标题和内容');
    return;
  }
  if (form.category === 'event' && form.eventCapacity !== null && form.eventCapacity <= 0) {
    ElMessage.warning('活动名额必须大于 0');
    return;
  }
  const data: any = {
    title: form.title,
    content: form.content,
    category: form.category,
    top: form.top,
  };
  if (form.category === 'event') {
    data.eventCapacity = form.eventCapacity;
    data.eventLocation = form.eventLocation || null;
    data.eventStartTime = form.eventStartTime || null;
    data.registrationDeadline = form.registrationDeadline || null;
  }
  await publishAnnouncement(data);
  Object.assign(form, {
    title: '',
    content: '',
    category: 'notice',
    top: false,
    eventCapacity: null,
    eventLocation: '',
    eventStartTime: '',
    registrationDeadline: '',
  });
  await fetchAnnouncements();
  ElMessage.success('公告已发布');
}

function openRegisterDialog(id: number) {
  currentEventId.value = id;
  registerForm.contactName = currentUser.value?.nickname || '';
  registerForm.contactPhone = currentUser.value?.phone || '';
  registerForm.participants = 1;
  registerDialogVisible.value = true;
}

async function confirmRegister() {
  if (!currentEventId.value) return;
  if (!registerForm.contactName) {
    ElMessage.warning('请填写联系人姓名');
    return;
  }
  if (!registerForm.contactPhone) {
    ElMessage.warning('请填写联系电话');
    return;
  }
  if (registerForm.participants == null || !Number.isFinite(registerForm.participants) || registerForm.participants < 1) {
    ElMessage.warning('参与人数必须大于 0');
    return;
  }
  const normalizedParticipants = Math.max(1, Math.floor(registerForm.participants));
  try {
    await registerEvent(currentEventId.value, {
      contactName: registerForm.contactName,
      contactPhone: registerForm.contactPhone,
      participants: normalizedParticipants,
    });
    registerDialogVisible.value = false;
    await fetchAnnouncements();
    ElMessage.success('报名成功');
  } catch (e: any) {
    ElMessage.error(e.message || '报名失败');
  }
}

async function handleCancel(id: number) {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '再想想',
      type: 'warning',
    });
    await cancelEventRegistration(id);
    await fetchAnnouncements();
    ElMessage.success('已取消报名');
  } catch {
    // 用户取消
  }
}

async function openRegistrationList(id: number) {
  viewingEventId.value = id;
  registrations.value = await listEventRegistrations(id);
  registrationDialogVisible.value = true;
}

async function handleCheckIn(registrationId: number) {
  await checkInEvent(registrationId);
  if (viewingEventId.value) {
    registrations.value = await listEventRegistrations(viewingEventId.value);
  }
  ElMessage.success('签到成功');
}

async function handleExport(announcementId: number) {
  const blob = await exportEventSignInSheet(announcementId);
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `活动_${announcementId}_签到表.csv`;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
  ElMessage.success('导出成功');
}

onMounted(fetchAnnouncements);
</script>

<template>
  <div class="page-grid two-col">
    <section class="section-panel">
      <div class="section-title">
        <h2>公告列表</h2>
      </div>
      <div v-if="announcements.length" class="list-stack">
        <AnnouncementCard
          v-for="announcement in announcements"
          :key="announcement.id"
          :announcement="announcement"
          @read="read"
          @register="openRegisterDialog"
          @cancel="handleCancel"
        >
          <template v-if="canManageEvent && announcement.category === 'event'" #extra>
            <el-button size="small" type="primary" link @click.stop="openRegistrationList(announcement.id)">
              报名名单
            </el-button>
            <el-button size="small" type="success" link @click.stop="handleExport(announcement.id)">
              导出签到表
            </el-button>
          </template>
        </AnnouncementCard>
      </div>
      <EmptyState v-else title="暂无公告" />
    </section>

    <section class="section-panel">
      <div class="section-title">
        <h2>物业发布</h2>
      </div>
      <el-form label-position="top">
        <el-form-item label="标题">
          <el-input v-model="form.title" maxlength="80" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" style="width: 100%">
            <el-option label="通知" value="notice" />
            <el-option label="活动" value="event" />
            <el-option label="紧急" value="urgent" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>

        <template v-if="form.category === 'event'">
          <el-form-item label="活动名额">
            <el-input-number v-model="form.eventCapacity" :min="0" :max="9999" placeholder="留空表示不限" style="width: 100%" />
          </el-form-item>
          <el-form-item label="活动地点">
            <el-input v-model="form.eventLocation" maxlength="100" placeholder="请输入活动地点" />
          </el-form-item>
          <el-form-item label="活动时间">
            <el-date-picker
              v-model="form.eventStartTime"
              type="datetime"
              placeholder="选择活动开始时间"
              style="width: 100%"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>
          <el-form-item label="报名截止">
            <el-date-picker
              v-model="form.registrationDeadline"
              type="datetime"
              placeholder="选择报名截止时间"
              style="width: 100%"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>
        </template>

        <el-form-item>
          <el-checkbox v-model="form.top">置顶公告</el-checkbox>
        </el-form-item>
        <PermissionButton permission="announcement:publish" @click="publish">发布公告</PermissionButton>
      </el-form>
    </section>
  </div>

  <el-dialog v-model="registerDialogVisible" title="活动报名" width="420px">
    <el-form label-position="top">
      <el-form-item label="联系人">
        <el-input v-model="registerForm.contactName" maxlength="32" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="registerForm.contactPhone" maxlength="20" />
      </el-form-item>
      <el-form-item label="参与人数">
        <el-input-number v-model="registerForm.participants" :min="1" :max="10" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="registerDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="confirmRegister">确认报名</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="registrationDialogVisible" title="报名名单" width="720px">
    <div class="registrations-header">
      <span>共 {{ registrations.length }} 人报名</span>
      <el-button type="primary" size="small" @click="handleExport(viewingEventId!)">导出签到表</el-button>
    </div>
    <el-table :data="registrations" stripe style="margin-top: 12px" max-height="480">
      <el-table-column label="序号" type="index" width="60" />
      <el-table-column prop="contactName" label="姓名" width="100" />
      <el-table-column prop="contactPhone" label="电话" width="130" />
      <el-table-column label="楼栋单元" width="120">
        <template #default="{ row }">
          {{ row.user?.building }}{{ row.user?.unit }}{{ row.user?.room }}
        </template>
      </el-table-column>
      <el-table-column prop="participants" label="人数" width="80" />
      <el-table-column prop="registeredAt" label="报名时间" width="150" />
      <el-table-column label="签到状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.checkedIn ? 'success' : 'info'" size="small">
            {{ row.checkedIn ? '已签到' : '未签到' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button
            type="primary"
            link
            size="small"
            :disabled="row.checkedIn"
            @click="handleCheckIn(row.id)"
          >
            签到
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-dialog>
</template>

<style scoped>
.registrations-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #606266;
}
</style>
