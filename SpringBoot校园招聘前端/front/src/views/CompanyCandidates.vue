<template>
  <div class="candidates-container">
    <el-card class="boss-card" shadow="never">
      <template #header>
        <div class="header">
          <div>
            <h2>通过人员</h2>
            <p>查看已通过/已面试/已录用的候选人信息</p>
          </div>
          <el-button type="primary" text @click="loadList">刷新</el-button>
        </div>
      </template>

      <div class="filters">
        <el-input v-model="keyword" placeholder="按姓名/账号搜索" clearable style="width: 240px" />
        <el-select v-model="status" style="width: 180px" clearable placeholder="状态">
          <el-option label="已通过" value="approved" />
          <el-option label="已面试" value="interviewed" />
          <el-option label="已录用" value="offered" />
        </el-select>
      </div>

      <el-table :data="filtered" v-loading="loading" stripe border>
        <el-table-column prop="job.title" label="岗位" min-width="160" />
        <el-table-column label="候选人" width="200">
          <template #default="{ row }">
            <div style="display:flex; flex-direction:column;">
              <span style="font-weight:600;">{{ row.student?.name || '-' }}</span>
              <span style="color:#909399; font-size:12px;">{{ row.student?.username || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" min-width="220">
          <template #default="{ row }">
            <div style="display:flex; flex-direction:column;">
              <span>{{ row.student?.phone || '-' }}</span>
              <span style="color:#909399; font-size:12px;">{{ row.student?.email || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="tagType(row.status)">{{ label(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="投递时间" width="180" />
        <el-table-column label="简历" width="120">
          <template #default="{ row }">
            <el-link v-if="row.resume?.attachmentUrl" :href="row.resume.attachmentUrl" target="_blank" type="primary">
              查看附件
            </el-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getReceivedResumes, type Application } from '@/api/application'

const loading = ref(false)
const list = ref<Application[]>([])
const keyword = ref('')
const status = ref<string>('')

const loadList = async () => {
  loading.value = true
  try {
    const res: any = await getReceivedResumes({
      page: 1,
      pageSize: 200,
      status: 'approved,interviewed,offered'
    })
    list.value = res.data.records || []
  } catch (e: any) {
    ElMessage.error(e.message || '加载通过人员失败')
  } finally {
    loading.value = false
  }
}

const label = (s: string) => {
  const map: Record<string, string> = {
    approved: '已通过',
    interviewed: '已面试',
    offered: '已录用'
  }
  return map[s] || s
}

const tagType = (s: string) => {
  const map: Record<string, string> = {
    approved: 'success',
    interviewed: 'warning',
    offered: 'success'
  }
  return map[s] || 'info'
}

const filtered = computed(() => {
  const k = keyword.value.trim()
  return list.value.filter(item => {
    const okStatus = !status.value || item.status === status.value
    if (!k) return okStatus
    const name = item.student?.name || ''
    const username = item.student?.username || ''
    return okStatus && (name.includes(k) || username.includes(k))
  })
})

onMounted(loadList)
</script>

<style scoped>
.candidates-container {
  padding: 0;
}
.boss-card {
  border-radius: 12px;
  border: 1px solid #eaeef5;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header h2 {
  margin: 0;
  font-size: 22px;
  color: #1f2d3d;
}
.header p {
  margin: 6px 0 0;
  color: #8a94a6;
  font-size: 13px;
}
.filters {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
  align-items: center;
}
</style>

