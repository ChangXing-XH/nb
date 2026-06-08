<template>
  <div class="resume-edit-container">
    <!-- 简历编辑表单 -->
    <el-card class="boss-card">
      <template #header>
        <div class="card-header">
          <h2>
            <el-icon><Edit /></el-icon>
            简历编辑
          </h2>
          <div>
            <el-button @click="handlePreview">
              <el-icon><View /></el-icon>
              预览
            </el-button>
            <el-button type="primary" :loading="saving" @click="handleSave" class="btn-boss-primary">
              <el-icon><Check /></el-icon>
              保存
            </el-button>
          </div>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <!-- 基本信息模块 -->
        <div v-if="isModuleVisible('basic')">
          <el-divider content-position="left">
            <span class="module-title">基本信息</span>
          </el-divider>
          
          <el-form-item label="姓名" prop="name">
            <el-input
              v-model="form.name"
              placeholder="请输入姓名"
              maxlength="50"
              @input="saveDraft"
            />
          </el-form-item>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="性别" prop="gender">
                <el-select v-model="form.gender" placeholder="请选择性别" style="width: 100%" @change="saveDraft">
                  <el-option label="男" value="男" />
                  <el-option label="女" value="女" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="出生日期" prop="birthDate">
                <el-date-picker
                  v-model="form.birthDate"
                  type="date"
                  placeholder="请选择出生日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                  @change="saveDraft"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="联系电话" prop="phone">
                <el-input
                  v-model="form.phone"
                  placeholder="请输入联系电话"
                  maxlength="20"
                  @input="saveDraft"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="邮箱" prop="email">
                <el-input
                  v-model="form.email"
                  placeholder="请输入邮箱"
                  maxlength="100"
                  @input="saveDraft"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 教育经历模块 -->
        <div v-if="isModuleVisible('education')">
          <el-divider content-position="left">
            <span class="module-title">教育经历</span>
          </el-divider>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历" prop="education">
              <el-select v-model="form.education" placeholder="请选择学历" style="width: 100%" @change="saveDraft">
                <el-option label="专科" value="专科" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毕业时间" prop="graduationDate">
              <el-date-picker
                v-model="form.graduationDate"
                type="date"
                placeholder="请选择毕业时间"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
                @change="saveDraft"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="学校" prop="school">
          <el-input
            v-model="form.school"
            placeholder="请输入学校名称"
            maxlength="100"
            @input="saveDraft"
          />
        </el-form-item>

        <el-form-item label="专业" prop="major">
          <el-input
            v-model="form.major"
            placeholder="请输入专业名称"
            maxlength="100"
            @input="saveDraft"
          />
        </el-form-item>

        </div>

        <!-- 专业技能模块 -->
        <div v-if="isModuleVisible('skills')">
          <el-divider content-position="left">
            <span class="module-title">专业技能</span>
          </el-divider>

        <el-form-item label="技能" prop="skills">
          <el-input
            v-model="form.skills"
            type="textarea"
            :rows="4"
            placeholder="请输入掌握的技能，如：Java、Vue、MySQL等，用逗号分隔"
            maxlength="500"
            show-word-limit
            @input="saveDraft"
          />
        </el-form-item>

        </div>

        <!-- 工作经历模块 -->
        <div v-if="isModuleVisible('experience')">
          <el-divider content-position="left">
            <span class="module-title">工作经历</span>
          </el-divider>

        <el-form-item label="实习/工作经历" prop="experience">
          <el-input
            v-model="form.experience"
            type="textarea"
            :rows="5"
            placeholder="请输入实习或工作经历，包括公司名称、职位、工作内容、时间等"
            maxlength="1000"
            show-word-limit
            @input="saveDraft"
          />
        </el-form-item>

        </div>

        <!-- 其他信息模块 -->
        <div v-if="isModuleVisible('selfIntroduction')">
          <el-divider content-position="left">
            <span class="module-title">其他信息</span>
          </el-divider>

        <el-form-item label="自我介绍" prop="selfIntroduction">
          <el-input
            v-model="form.selfIntroduction"
            type="textarea"
            :rows="4"
            placeholder="请输入自我介绍，包括个人特点、职业规划等"
            maxlength="500"
            show-word-limit
            @input="saveDraft"
          />
        </el-form-item>

        </div>

        <!-- 附件模块 -->
        <div v-if="isModuleVisible('attachment')">
          <el-divider content-position="left">
            <span class="module-title">简历附件</span>
          </el-divider>
          <el-form-item label="简历PDF">
            <el-upload
              class="resume-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders()"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              :before-upload="beforeUpload"
              :show-file-list="false"
              accept=".pdf"
              :with-credentials="false"
            >
              <el-button type="primary" class="btn-boss-primary">
                <el-icon><Upload /></el-icon>
                上传PDF简历
              </el-button>
              <template #tip>
                <div class="el-upload__tip">
                  只能上传PDF文件，且不超过5MB
                  <el-link
                    v-if="form.attachmentUrl || form.pdfUrl"
                    type="primary"
                    :href="form.attachmentUrl || form.pdfUrl"
                    target="_blank"
                    style="margin-left: 10px"
                  >
                    查看已上传的简历
                  </el-link>
                </div>
              </template>
            </el-upload>
          </el-form-item>
        </div>
      </el-form>
    </el-card>

    <!-- 预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      title="简历预览"
      width="800px"
    >
      <div class="resume-preview">
        <h3>基本信息</h3>
        <p><strong>姓名：</strong>{{ form.name || '未填写' }}</p>
        <p><strong>性别：</strong>{{ form.gender || '未填写' }}</p>
        <p><strong>出生日期：</strong>{{ form.birthDate || '未填写' }}</p>
        <p><strong>联系电话：</strong>{{ form.phone || '未填写' }}</p>
        <p><strong>邮箱：</strong>{{ form.email || '未填写' }}</p>
        
        <h3>教育经历</h3>
        <p><strong>学历：</strong>{{ form.education || '未填写' }}</p>
        <p><strong>学校：</strong>{{ form.school || '未填写' }}</p>
        <p><strong>专业：</strong>{{ form.major || '未填写' }}</p>
        <p><strong>毕业时间：</strong>{{ form.graduationDate || '未填写' }}</p>
        
        <h3>专业技能</h3>
        <p style="white-space: pre-wrap;">{{ form.skills || '未填写' }}</p>
        
        <h3>工作经历</h3>
        <p style="white-space: pre-wrap;">{{ form.experience || form.internship || '未填写' }}</p>
        
        <h3>自我介绍</h3>
        <p style="white-space: pre-wrap;">{{ form.selfIntroduction || '未填写' }}</p>
        
        <h3>简历附件</h3>
        <p v-if="form.attachmentUrl || form.pdfUrl">
          <el-link :href="form.attachmentUrl || form.pdfUrl" target="_blank">查看PDF简历</el-link>
        </p>
        <p v-else>未上传</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Upload, Edit, View, Check } from '@element-plus/icons-vue'
import { getMyResume, saveResume, type Resume } from '../../api/resume'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const formRef = ref<FormInstance>()
const saving = ref(false)
const previewVisible = ref(false)

// 简化：不再提供模板切换，所有模块默认都显示
const isModuleVisible = (_module: string): boolean => true

const form = reactive<Resume>({
  name: '',
  gender: '',
  birthDate: '',
  phone: '',
  email: '',
  education: '',
  school: '',
  major: '',
  graduationDate: '',
  experience: '',
  skills: '',
  selfIntroduction: '',
  internship: '', // 兼容旧字段
  attachmentUrl: '',
  pdfUrl: '' // 兼容旧字段
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$|^[\d-]+$/, message: '请输入正确的电话号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  education: [
    { required: true, message: '请选择学历', trigger: 'change' }
  ],
  school: [
    { required: true, message: '请输入学校名称', trigger: 'blur' }
  ],
  major: [
    { required: true, message: '请输入专业', trigger: 'blur' }
  ],
  skills: [
    { required: true, message: '请输入技能', trigger: 'blur' }
  ]
}

// 上传配置
const uploadUrl = 'http://localhost:8080/api/resume/upload'
const uploadHeaders = () => {
  return {
    Authorization: `Bearer ${userStore.token}`
  }
}

// 保存草稿到localStorage
const saveDraft = () => {
  const draft = {
    name: form.name,
    gender: form.gender,
    birthDate: form.birthDate,
    phone: form.phone,
    email: form.email,
    education: form.education,
    school: form.school,
    major: form.major,
    graduationDate: form.graduationDate,
    experience: form.experience,
    skills: form.skills,
    selfIntroduction: form.selfIntroduction,
    internship: form.internship, // 兼容旧字段
    attachmentUrl: form.attachmentUrl,
    pdfUrl: form.pdfUrl, // 兼容旧字段
    timestamp: Date.now()
  }
  localStorage.setItem('resume_draft', JSON.stringify(draft))
}

// 加载草稿
const loadDraft = () => {
  const draftStr = localStorage.getItem('resume_draft')
  if (draftStr) {
    try {
      const draft = JSON.parse(draftStr)
      // 检查草稿是否在24小时内
      if (Date.now() - draft.timestamp < 24 * 60 * 60 * 1000) {
        form.name = draft.name || ''
        form.gender = draft.gender || ''
        form.birthDate = draft.birthDate || ''
        form.phone = draft.phone || ''
        form.email = draft.email || ''
        form.education = draft.education || ''
        form.school = draft.school || ''
        form.major = draft.major || ''
        form.graduationDate = draft.graduationDate || ''
        form.experience = draft.experience || ''
        form.skills = draft.skills || ''
        form.selfIntroduction = draft.selfIntroduction || ''
        form.internship = draft.internship || '' // 兼容旧字段
        form.attachmentUrl = draft.attachmentUrl || ''
        form.pdfUrl = draft.pdfUrl || '' // 兼容旧字段
        ElMessage.info('已加载草稿')
      }
    } catch (error) {
      console.error('加载草稿失败:', error)
    }
  }
}

// 上传前验证
const beforeUpload = (file: File) => {
  const isPDF = file.type === 'application/pdf'
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isPDF) {
    ElMessage.error('只能上传PDF格式的文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('文件大小不能超过5MB!')
    return false
  }
  return true
}

// 上传成功
const handleUploadSuccess = (response: any) => {
  // el-upload组件的响应处理
  if (response && typeof response === 'object') {
    if (response.code === 200) {
      const url = response.data?.url || response.data
      if (url) {
        form.attachmentUrl = url
        form.pdfUrl = url // 兼容旧字段
        saveDraft()
        ElMessage.success('上传成功')
      } else {
        ElMessage.error('上传成功，但未返回文件URL')
      }
    } else {
      ElMessage.error(response.message || '上传失败')
    }
  } else if (typeof response === 'string') {
    // 如果是字符串，直接作为URL使用
    form.attachmentUrl = response
    form.pdfUrl = response
    saveDraft()
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传响应格式错误')
  }
}

// 上传失败
const handleUploadError = () => {
  ElMessage.error('上传失败，请重试')
}

// 保存简历
const handleSave = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        // 准备提交数据，确保experience字段有值（兼容internship字段）
        const submitData: Resume = {
          ...form,
          experience: form.experience || form.internship || ''
        }
        // 移除不需要提交的字段
        delete (submitData as any).internship
        delete (submitData as any).pdfUrl
        
        const response: any = await saveResume(submitData)
        if (response.code === 200) {
          ElMessage.success('保存成功')
          // 清除草稿
          localStorage.removeItem('resume_draft')
          // 更新form的id和数据
          if (response.data) {
            if (response.data.id) {
              form.id = response.data.id
            }
            // 更新所有字段
            Object.assign(form, response.data)
            // 同步兼容字段
            form.internship = response.data.experience || response.data.internship || ''
            form.pdfUrl = response.data.attachmentUrl || response.data.pdfUrl || ''
          }
        } else {
          ElMessage.error(response.message || '保存失败')
        }
      } catch (error: any) {
        ElMessage.error(error.message || '保存失败')
      } finally {
        saving.value = false
      }
    }
  })
}

// 预览简历
const handlePreview = () => {
  previewVisible.value = true
}

// 加载简历数据
const loadResume = async () => {
  try {
    const response: any = await getMyResume()
    if (response.code === 200 && response.data) {
      const data = response.data
      // 将后端数据映射到表单
      form.id = data.id
      form.studentId = data.studentId
      form.name = data.name || ''
      form.gender = data.gender || ''
      form.birthDate = data.birthDate || ''
      form.phone = data.phone || ''
      form.email = data.email || ''
      form.education = data.education || ''
      form.school = data.school || ''
      form.major = data.major || ''
      form.graduationDate = data.graduationDate || ''
      form.experience = data.experience || ''
      form.skills = data.skills || ''
      form.selfIntroduction = data.selfIntroduction || ''
      form.attachmentUrl = data.attachmentUrl || ''
      // 兼容旧字段
      form.internship = data.experience || data.internship || ''
      form.pdfUrl = data.attachmentUrl || data.pdfUrl || ''
    } else {
      // 如果没有简历，尝试加载草稿
      loadDraft()
    }
  } catch (error: any) {
    // 如果获取失败，尝试加载草稿
    loadDraft()
  }
}

onMounted(() => {
  loadResume()
})
</script>

<style scoped>
.resume-edit-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.resume-uploader {
  margin-top: 10px;
}

.resume-preview {
  line-height: 1.8;
}

.resume-preview h3 {
  margin-top: 20px;
  margin-bottom: 10px;
  color: #409eff;
  font-size: 16px;
  font-weight: 600;
}

.resume-preview h3:first-child {
  margin-top: 0;
}

.resume-preview p {
  margin: 0;
  color: #606266;
  white-space: pre-wrap;
}
</style>

