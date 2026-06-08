<template>
  <el-dialog
    v-model="visible"
    title="投递简历"
    width="600px"
    @close="handleClose"
  >
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="5" animated />
    </div>
    
    <div v-else>
      <el-alert
        v-if="!resume"
        title="提示"
        type="warning"
        :closable="false"
        show-icon
      >
        您还没有创建简历，请先创建简历后再投递。
      </el-alert>

      <div v-else>
        <h3 style="margin-bottom: 15px">岗位信息</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="岗位标题">{{ jobInfo.title }}</el-descriptions-item>
          <el-descriptions-item label="薪资范围">
            {{ jobInfo.salaryMin ? jobInfo.salaryMin + 'k' : '' }}
            {{ jobInfo.salaryMin && jobInfo.salaryMax ? '-' : '' }}
            {{ jobInfo.salaryMax ? jobInfo.salaryMax + 'k' : '' }}
            {{ !jobInfo.salaryMin && !jobInfo.salaryMax ? jobInfo.salaryRange || '面议' : '' }}
          </el-descriptions-item>
          <el-descriptions-item label="工作地点">{{ jobInfo.location }}</el-descriptions-item>
        </el-descriptions>

        <h3 style="margin: 20px 0 15px 0">简历预览</h3>
        <el-card class="resume-preview-card">
          <div class="resume-content">
            <div class="resume-item">
              <strong>教育背景：</strong>
              <span>{{ resume.education || '未填写' }}</span>
            </div>
            <div class="resume-item">
              <strong>专业：</strong>
              <span>{{ resume.major || '未填写' }}</span>
            </div>
            <div class="resume-item">
              <strong>技能：</strong>
              <span>{{ resume.skills || '未填写' }}</span>
            </div>
            <div class="resume-item">
              <strong>实习经历：</strong>
              <span>{{ resume.internship || resume.experience || '未填写' }}</span>
            </div>
            <div v-if="resume.pdfUrl || resume.attachmentUrl" class="resume-item">
              <strong>PDF简历：</strong>
              <el-link :href="resume.attachmentUrl || resume.pdfUrl" target="_blank" type="primary">
                查看PDF简历
              </el-link>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button
          type="primary"
          :loading="submitting"
          :disabled="!resume"
          @click="handleConfirm"
        >
          确认投递
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyResume, type Resume } from '../../api/resume'
import { applyJob } from '../../api/application'
import type { Job } from '../../api/job'

interface Props {
  modelValue: boolean
  jobInfo: Job
}

const props = defineProps<Props>()
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const visible = ref(false)
const loading = ref(false)
const submitting = ref(false)
const resume = ref<Resume | null>(null)

// 监听modelValue变化
watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    loadResume()
  }
})

// 监听visible变化，同步到父组件
watch(visible, (val) => {
  emit('update:modelValue', val)
})

// 加载简历
const loadResume = async () => {
  loading.value = true
  try {
    const response: any = await getMyResume()
    if (response.code === 200 && response.data) {
      resume.value = response.data
    } else {
      resume.value = null
    }
  } catch (error: any) {
    resume.value = null
  } finally {
    loading.value = false
  }
}

// 确认投递
const handleConfirm = async () => {
  if (!resume.value || !props.jobInfo.id) {
    ElMessage.warning('请先创建简历')
    return
  }

  if (!resume.value.id) {
    ElMessage.warning('简历ID不存在，请先保存简历')
    return
  }

  submitting.value = true
  try {
    const response: any = await applyJob(props.jobInfo.id, resume.value.id)
    if (response.code === 200) {
      ElMessage.success('投递成功！')
      emit('success')
      handleClose()
    } else {
      ElMessage.error(response.message || '投递失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '投递失败')
  } finally {
    submitting.value = false
  }
}

// 关闭对话框
const handleClose = () => {
  visible.value = false
  resume.value = null
}
</script>

<style scoped>
.loading-container {
  padding: 20px;
}

.resume-preview-card {
  margin-top: 10px;
}

.resume-content {
  line-height: 1.8;
}

.resume-item {
  margin-bottom: 15px;
}

.resume-item:last-child {
  margin-bottom: 0;
}

.resume-item strong {
  color: #303133;
  margin-right: 8px;
}

.resume-item span {
  color: #606266;
  white-space: pre-wrap;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>

