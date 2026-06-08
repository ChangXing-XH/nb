<template>
  <div class="resume-container">
    <el-card class="resume-card">
      <template #header>
        <div class="card-header">
          <div class="title-area">
            <h2>我的简历</h2>
            <el-tag v-if="selectedTemplateLabel" size="small" type="success">
              当前模板
            </el-tag>
          </div>
          <div class="actions">
            <el-button @click="goToEdit">
              <el-icon><Edit /></el-icon>
              {{ resume ? '编辑简历' : '创建简历' }}
            </el-button>
            <el-button v-if="resume" type="primary" @click="downloadPdf">
              <el-icon><Document /></el-icon>
              下载PDF
            </el-button>
          </div>
        </div>
      </template>

      <div v-if="loading" style="text-align: center; padding: 40px;">
        <el-icon class="is-loading"><Loading /></el-icon>
        <p>加载中...</p>
      </div>

      <div v-else-if="resume" class="resume-content">
        <div ref="printAreaRef">
          <!-- 标准模板 -->
          <section v-if="templateId === 'standard'" class="template-standard">
            <header class="resume-header">
              <div class="avatar-wrapper">
                <el-avatar :size="80" :src="avatarUrl">
                  {{ resume.name?.[0] || '简' }}
                </el-avatar>
              </div>
              <div class="base-info">
                <h2>{{ resume.name || '未填写姓名' }}</h2>
                <p class="job-intent">{{ resume.major || '求职意向：未填写' }}</p>
                <div class="contact-row">
                  <span>{{ resume.phone || '电话：未填写' }}</span>
                  <span>{{ resume.email || '邮箱：未填写' }}</span>
                  <span>{{ resume.school || '学校：未填写' }}</span>
                </div>
              </div>
            </header>
            <main class="resume-main two-column">
              <section class="left">
                <h3>教育背景</h3>
                <p>{{ resume.education || '未填写学历' }}</p>
                <p>{{ resume.school || '未填写学校' }} · {{ resume.major || '未填写专业' }}</p>
                <p>{{ resume.graduationDate || '毕业时间未填写' }}</p>
                <h3>技能特长</h3>
                <p class="multiline">{{ resume.skills || '未填写技能' }}</p>
              </section>
              <section class="right">
                <h3>实习 / 工作经历</h3>
                <p class="multiline">{{ resume.experience || '未填写经历' }}</p>
                <h3>自我介绍</h3>
                <p class="multiline">{{ resume.selfIntroduction || '未填写自我介绍' }}</p>
              </section>
            </main>
          </section>

          <!-- 专业模板 -->
          <section v-else-if="templateId === 'professional'" class="template-professional">
            <header class="top-banner">
              <div class="banner-main">
                <div class="name-block">
                  <h1>{{ resume.name || '未填写姓名' }}</h1>
                  <p>{{ resume.major || '求职方向：未填写' }}</p>
                </div>
                <div class="contact-block">
                  <p>{{ resume.phone || '电话：未填写' }}</p>
                  <p>{{ resume.email || '邮箱：未填写' }}</p>
                  <p>{{ resume.school || '学校：未填写' }}</p>
                </div>
              </div>
            </header>
            <main class="content-block">
              <section>
                <h3>教育背景</h3>
                <div class="timeline-item">
                  <div class="dot" />
                  <div class="timeline-content">
                    <p class="timeline-title">{{ resume.school || '未填写学校' }} · {{ resume.major || '未填写专业' }}</p>
                    <p class="timeline-sub">{{ resume.education || '未填写学历' }} ｜ {{ resume.graduationDate || '毕业时间未填写' }}</p>
                  </div>
                </div>
              </section>
              <section>
                <h3>技能特长</h3>
                <p class="multiline">{{ resume.skills || '未填写技能' }}</p>
              </section>
              <section>
                <h3>实习 / 工作经历</h3>
                <p class="multiline">{{ resume.experience || '未填写经历' }}</p>
              </section>
              <section>
                <h3>自我评价</h3>
                <p class="multiline">{{ resume.selfIntroduction || '未填写自我介绍' }}</p>
              </section>
            </main>
          </section>

          <!-- 学术模板 -->
          <section v-else class="template-academic">
            <div class="side-bar" />
            <div class="academic-main">
              <header class="academic-header">
                <div>
                  <h1>{{ resume.name || '未填写姓名' }}</h1>
                  <p>{{ resume.school || '未填写学校' }} · {{ resume.major || '未填写专业' }}</p>
                </div>
                <div class="academic-contact">
                  <p>{{ resume.phone || '电话：未填写' }}</p>
                  <p>{{ resume.email || '邮箱：未填写' }}</p>
                </div>
              </header>
              <section class="card">
                <h3>教育背景</h3>
                <p>{{ resume.education || '未填写学历' }}</p>
                <p>{{ resume.graduationDate || '毕业时间未填写' }}</p>
              </section>
              <section class="card">
                <h3>科研 / 项目经历</h3>
                <p class="multiline">{{ resume.experience || '未填写经历' }}</p>
              </section>
              <section class="card">
                <h3>技能与证书</h3>
                <p class="multiline">{{ resume.skills || '未填写技能' }}</p>
              </section>
              <section class="card">
                <h3>个人陈述</h3>
                <p class="multiline">{{ resume.selfIntroduction || '未填写自我介绍' }}</p>
              </section>
            </div>
          </section>
        </div>

        <div class="attachment-row">
          <span>简历附件：</span>
          <el-link v-if="resume.attachmentUrl" :href="resume.attachmentUrl" target="_blank" type="primary">
            查看已上传的PDF
          </el-link>
          <span v-else>未上传</span>
        </div>
      </div>

      <el-empty v-else description="您还没有创建简历，请先创建简历">
        <el-button type="primary" @click="goToEdit">创建简历</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit, Loading, Document } from '@element-plus/icons-vue'
import { getMyResume, type Resume } from '../api/resume'
import { useUserStore } from '@/stores/user'
import { resolveAssetUrl } from '@/utils/asset'
import html2canvas from 'html2canvas'
import jsPDF from 'jspdf'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const resume = ref<Resume | null>(null)
const printAreaRef = ref<HTMLElement | null>(null)

const templateId = ref<string>(localStorage.getItem('selected_resume_template') || 'standard')

const selectedTemplateLabel = computed(() => {
  const map: Record<string, string> = {
    standard: '标准模板',
    professional: '专业模板',
    academic: '学术模板'
  }
  return map[templateId.value] || ''
})

const avatarUrl = computed(() => resolveAssetUrl(userStore.userInfo?.avatarUrl))

// 加载简历
const loadResume = async () => {
  loading.value = true
  try {
    const response: any = await getMyResume()
    if (response.code === 200 && response.data) {
      resume.value = response.data
    }
  } catch (error: any) {
    if (error.response?.status !== 404) {
      console.error('加载简历失败:', error)
    }
  } finally {
    loading.value = false
  }
}

// 跳转到编辑页面
const goToEdit = () => {
  router.push('/resume-edit')
}

// 下载为 PDF
const downloadPdf = async () => {
  if (!printAreaRef.value) {
    ElMessage.error('暂无可导出的简历内容')
    return
  }
  try {
    const element = printAreaRef.value
    const canvas = await html2canvas(element as HTMLElement, {
      scale: 2,
      useCORS: true
    })
    const imgData = canvas.toDataURL('image/png')
    const pdf = new jsPDF('p', 'mm', 'a4')
    const pdfWidth = pdf.internal.pageSize.getWidth()
    const pdfHeight = (canvas.height * pdfWidth) / canvas.width
    pdf.addImage(imgData, 'PNG', 0, 0, pdfWidth, pdfHeight)
    pdf.save(`${resume.value?.name || '我的简历'}.pdf`)
  } catch (e: any) {
    ElMessage.error(e.message || '导出PDF失败，请稍后重试')
  }
}

onMounted(() => {
  loadResume()
})
</script>

<style scoped>
.resume-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.actions {
  display: flex;
  gap: 8px;
}

.resume-content {
  padding: 20px 0;
}

.template-standard,
.template-professional,
.template-academic {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC',
    'Helvetica Neue', Arial, 'Microsoft Yahei', sans-serif;
}

.resume-header {
  display: flex;
  gap: 20px;
  border-bottom: 2px solid #f2f2f2;
  padding-bottom: 16px;
  margin-bottom: 16px;
}

.avatar-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
}

.base-info h2 {
  margin: 0 0 4px;
  font-size: 22px;
}

.job-intent {
  margin: 0 0 8px;
  color: #909399;
}

.contact-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 13px;
  color: #606266;
}

.resume-main.two-column {
  display: grid;
  grid-template-columns: 1.1fr 1.4fr;
  gap: 24px;
}

.resume-main h3 {
  font-size: 16px;
  margin-bottom: 8px;
  color: #303133;
  border-left: 3px solid #409eff;
  padding-left: 8px;
}

.multiline {
  white-space: pre-wrap;
  line-height: 1.6;
}

.top-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 24px;
  border-radius: 8px 8px 0 0;
}

.banner-main {
  display: flex;
  justify-content: space-between;
}

.name-block h1 {
  margin: 0 0 6px;
}

.content-block {
  padding: 20px 16px;
}

.content-block h3 {
  margin-top: 12px;
  margin-bottom: 8px;
  color: #303133;
}

.timeline-item {
  display: flex;
  gap: 10px;
  margin-bottom: 8px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #409eff;
  margin-top: 6px;
}

.timeline-title {
  font-weight: 500;
}

.timeline-sub {
  font-size: 13px;
  color: #909399;
}

.template-academic {
  display: flex;
}

.side-bar {
  width: 6px;
  background: linear-gradient(180deg, #409eff 0%, #67c23a 100%);
  border-radius: 6px;
  margin-right: 16px;
}

.academic-main {
  flex: 1;
}

.academic-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.academic-contact p {
  margin: 0;
  font-size: 13px;
  color: #606266;
}

.card {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 12px 14px;
  margin-bottom: 10px;
}

.card h3 {
  margin: 0 0 6px;
  font-size: 15px;
}

.attachment-row {
  margin-top: 16px;
  font-size: 13px;
  color: #606266;
}
</style>

