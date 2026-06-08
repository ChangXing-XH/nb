<template>
  <div class="job-form-container">
    <el-card>
      <template #header>
        <h2>{{ isEdit ? '编辑岗位' : '发布岗位' }}</h2>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="岗位标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入岗位标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="薪资范围">
          <div style="display: flex; align-items: center; gap: 10px; width: 100%">
            <el-input-number
              v-model="form.salaryMin"
              :min="0"
              :max="999999"
              :precision="0"
              placeholder="最低薪资"
              style="flex: 1"
            />
            <span>-</span>
            <el-input-number
              v-model="form.salaryMax"
              :min="0"
              :max="999999"
              :precision="0"
              placeholder="最高薪资"
              style="flex: 1"
            />
          </div>
        </el-form-item>

        <el-form-item label="工作类型">
          <el-select v-model="form.workType" placeholder="请选择工作类型">
            <el-option label="全职" value="全职" />
            <el-option label="兼职" value="兼职" />
            <el-option label="实习" value="实习" />
          </el-select>
        </el-form-item>

        <el-form-item label="工作地点" prop="location">
          <el-input
            v-model="form.location"
            placeholder="请输入工作地点"
            maxlength="100"
          />
        </el-form-item>

        <el-form-item label="岗位要求" prop="requirements">
          <el-input
            v-model="form.requirements"
            type="textarea"
            :rows="6"
            placeholder="请输入岗位要求，如：学历要求、工作经验、技能要求等"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="岗位描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="请输入岗位描述（选填）"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            提交
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { createJob, updateJob, getJobById, type Job } from '../../api/job'

const router = useRouter()
const route = useRoute()

const formRef = ref<FormInstance>()
const submitting = ref(false)
const isEdit = ref(false)
const jobId = ref<number>()

const form = reactive<Job>({
  title: '',
  salaryMin: undefined,
  salaryMax: undefined,
  location: '',
  requirements: '',
  description: '',
  workType: '全职'
})

const rules: FormRules = {
  title: [
    { required: true, message: '请输入岗位标题', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入工作地点', trigger: 'blur' }
  ],
  requirements: [
    { required: true, message: '请输入岗位要求', trigger: 'blur' }
  ]
}

// 加载岗位详情（编辑时）
const loadJobDetail = async (id: number) => {
  try {
    const response: any = await getJobById(id)
    if (response.code === 200) {
      const job = response.data
      Object.assign(form, job)
      // 如果有薪资范围，可以设置salaryRange用于显示
      if (job.salaryMin && job.salaryMax) {
        form.salaryRange = `${job.salaryMin}k-${job.salaryMax}k`
      }
    } else {
      ElMessage.error(response.message || '获取岗位详情失败')
      router.back()
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取岗位详情失败')
    router.back()
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        let response: any
        if (isEdit.value && jobId.value) {
          // 更新岗位
          response = await updateJob(jobId.value, form)
        } else {
          // 创建岗位
          response = await createJob(form)
        }

        if (response.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功' : '发布成功')
          router.push('/job-list')
        } else {
          ElMessage.error(response.message || (isEdit.value ? '更新失败' : '发布失败'))
        }
      } catch (error: any) {
        ElMessage.error(error.message || (isEdit.value ? '更新失败' : '发布失败'))
      } finally {
        submitting.value = false
      }
    }
  })
}

// 取消
const handleCancel = () => {
  router.back()
}

onMounted(() => {
  const id = route.query.id
  if (id) {
    isEdit.value = true
    jobId.value = Number(id)
    loadJobDetail(jobId.value)
  }
})
</script>

<style scoped>
.job-form-container {
  padding: 0;
}
</style>

