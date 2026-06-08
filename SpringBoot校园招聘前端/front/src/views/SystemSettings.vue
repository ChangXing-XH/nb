<template>
  <div class="settings-container">
    <el-card class="boss-card" shadow="never">
      <template #header>
        <div class="header">
          <div>
            <h2>系统设置</h2>
            <p>企业级平台参数配置中心</p>
          </div>
          <el-button type="primary" class="btn-boss-primary" :loading="saving" @click="saveSettings">
            保存配置
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="settings-tabs">
        <el-tab-pane label="平台配置" name="platform">
          <el-form :model="form.platform" label-width="130px">
            <el-form-item label="平台名称">
              <el-input v-model="form.platform.systemName" maxlength="40" />
            </el-form-item>
            <el-form-item label="技术支持邮箱">
              <el-input v-model="form.platform.supportEmail" maxlength="100" />
            </el-form-item>
            <el-form-item label="允许注册角色">
              <el-checkbox-group v-model="form.platform.allowedRoles">
                <el-checkbox label="student">学生</el-checkbox>
                <el-checkbox label="company">企业</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="安全配置" name="security">
          <el-form :model="form.security" label-width="180px">
            <el-form-item label="密码最小长度">
              <el-input-number v-model="form.security.passwordMinLength" :min="6" :max="32" />
            </el-form-item>
            <el-form-item label="登录失败锁定阈值">
              <el-input-number v-model="form.security.loginRetryLimit" :min="3" :max="20" />
            </el-form-item>
            <el-form-item label="开启强密码策略">
              <el-switch v-model="form.security.strongPassword" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="通知配置" name="notify">
          <el-form :model="form.notify" label-width="180px">
            <el-form-item label="邮箱通知">
              <el-switch v-model="form.notify.emailNotify" />
            </el-form-item>
            <el-form-item label="新投递提醒">
              <el-switch v-model="form.notify.newApplyNotify" />
            </el-form-item>
            <el-form-item label="简历状态变更提醒">
              <el-switch v-model="form.notify.statusChangeNotify" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

const STORAGE_KEY = 'system_settings'
const activeTab = ref('platform')
const saving = ref(false)

const form = reactive({
  platform: {
    systemName: '校园招聘系统',
    supportEmail: 'support@campus-job.com',
    allowedRoles: ['student', 'company'] as string[]
  },
  security: {
    passwordMinLength: 8,
    loginRetryLimit: 5,
    strongPassword: true
  },
  notify: {
    emailNotify: true,
    newApplyNotify: true,
    statusChangeNotify: true
  }
})

const loadSettings = () => {
  const cache = localStorage.getItem(STORAGE_KEY)
  if (!cache) return
  try {
    const parsed = JSON.parse(cache)
    Object.assign(form.platform, parsed.platform || {})
    Object.assign(form.security, parsed.security || {})
    Object.assign(form.notify, parsed.notify || {})
  } catch (_e) {
    // ignore invalid local cache
  }
}

const saveSettings = async () => {
  if (!form.platform.systemName.trim()) {
    ElMessage.warning('平台名称不能为空')
    activeTab.value = 'platform'
    return
  }
  if (!form.platform.supportEmail.trim()) {
    ElMessage.warning('技术支持邮箱不能为空')
    activeTab.value = 'platform'
    return
  }
  if (form.platform.allowedRoles.length === 0) {
    ElMessage.warning('至少启用一个注册角色')
    activeTab.value = 'platform'
    return
  }

  saving.value = true
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(form))
    ElMessage.success('系统设置保存成功')
  } finally {
    saving.value = false
  }
}

loadSettings()
</script>

<style scoped>
.settings-container {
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
.settings-tabs {
  margin-top: 6px;
}
.btn-boss-primary {
  border-radius: 8px;
}
</style>

