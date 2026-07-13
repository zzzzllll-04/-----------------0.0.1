<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getUserMenuTree } from '@/api/system'
import {
  Odometer, Grid, Cpu, User, Avatar, ArrowDown, Menu as MenuIcon,
  SwitchButton, Fold, Expand, Setting, Document, DataAnalysis, Monitor, Bell,
  Collection, Medal, Grape, ChatDotRound
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)

// 图标映射表
const iconMap = {
  Odometer, Grid, Cpu, User, Avatar, Menu: MenuIcon,
  Setting, Document, DataAnalysis, Monitor, Bell,
  Collection, Medal, Grape, ChatDotRound
}

// 动态菜单
const dynamicMenus = ref([])

async function loadMenus() {
  try {
    const res = await getUserMenuTree()
    dynamicMenus.value = res.data || []
  } catch {
    // 回退到静态路由
    dynamicMenus.value = []
  }
}

const activeMenu = computed(() => route.path)

function handleMenuClick(path) {
  if (path) router.push(path)
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

onMounted(async () => {
  if (!userStore.userInfo) await userStore.fetchCurrentUser()
  loadMenus()
})
</script>

<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="aside-header">
        <span v-if="!isCollapse" class="logo-text">🌾 智能农田</span>
        <span v-else class="logo-text">🌾</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#0a3d0a"
        text-color="rgba(255,255,255,0.7)"
        active-text-color="#fff"
      >
        <!-- 动态菜单 -->
        <template v-if="dynamicMenus.length > 0">
          <template v-for="item in dynamicMenus" :key="item.id">
            <!-- 有子菜单 -->
            <el-sub-menu v-if="item.children && item.children.length > 0" :index="String(item.id)">
              <template #title>
                <el-icon>
                  <component :is="iconMap[item.icon] || MenuIcon" />
                </el-icon>
                <span>{{ item.menuName }}</span>
              </template>
              <el-menu-item
                v-for="child in item.children"
                :key="child.id"
                :index="child.path"
                @click="handleMenuClick(child.path)"
              >
                <el-icon>
                  <component :is="iconMap[child.icon] || MenuIcon" />
                </el-icon>
                <span>{{ child.menuName }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 叶子菜单 -->
            <el-menu-item
              v-else
              :index="item.path"
              @click="handleMenuClick(item.path)"
            >
              <el-icon>
                <component :is="iconMap[item.icon] || MenuIcon" />
              </el-icon>
              <template #title>{{ item.menuName }}</template>
            </el-menu-item>
          </template>
        </template>

        <!-- 静态回退菜单（API 不可用时显示） -->
        <template v-else>
          <el-menu-item index="/dashboard">
            <el-icon><Odometer /></el-icon>
            <template #title>数据大屏</template>
          </el-menu-item>

          <el-menu-item index="/map" @click="handleMenuClick('/map')">
            <el-icon><Monitor /></el-icon>
            <template #title>GIS地图</template>
          </el-menu-item>

          <el-menu-item index="/ai/assistant" @click="handleMenuClick('/ai/assistant')">
            <el-icon><ChatDotRound /></el-icon>
            <template #title>AI农技助手</template>
          </el-menu-item>

          <el-sub-menu index="farmland-group">
            <template #title>
              <el-icon><Grid /></el-icon>
              <span>农田管理</span>
            </template>
            <el-menu-item index="/farmland" @click="handleMenuClick('/farmland')">
              <span>地块列表</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="iot-group">
            <template #title>
              <el-icon><Cpu /></el-icon>
              <span>设备管理</span>
            </template>
            <el-menu-item index="/iot/device" @click="handleMenuClick('/iot/device')">
              <span>设备列表</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="reference-group">
            <template #title>
              <el-icon><Collection /></el-icon>
              <span>数据参考</span>
            </template>
            <el-menu-item index="/reference/agri-stats" @click="handleMenuClick('/reference/agri-stats')">
              <span>农业统计</span>
            </el-menu-item>
            <el-menu-item index="/reference/crop-varieties" @click="handleMenuClick('/reference/crop-varieties')">
              <span>作物品种</span>
            </el-menu-item>
            <el-menu-item index="/reference/geo-products" @click="handleMenuClick('/reference/geo-products')">
              <span>地理标志产品</span>
            </el-menu-item>
            <el-menu-item index="/reference/pest-knowledge" @click="handleMenuClick('/reference/pest-knowledge')">
              <span>病虫害知识库</span>
            </el-menu-item>
            <el-menu-item index="/reference/climate" @click="handleMenuClick('/reference/climate')">
              <span>气候数据</span>
            </el-menu-item>
            <el-menu-item index="/reference/crop-prices" @click="handleMenuClick('/reference/crop-prices')">
              <span>农产品价格</span>
            </el-menu-item>
            <el-menu-item index="/reference/facility-agri" @click="handleMenuClick('/reference/facility-agri')">
              <span>设施农业</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="system-group">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/system/user" @click="handleMenuClick('/system/user')">
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="/system/role" @click="handleMenuClick('/system/role')">
              <span>角色管理</span>
            </el-menu-item>
            <el-menu-item index="/system/menu" @click="handleMenuClick('/system/menu')">
              <span>菜单管理</span>
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-button text @click="toggleCollapse">
            <el-icon :size="20">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-dropdown trigger="click">
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{ userStore.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  {{ userStore.username }}
                  <el-tag v-if="userStore.isAdmin" size="small" type="danger" style="margin-left:8px">管理员</el-tag>
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout-container { height: 100vh; }
.layout-aside { background: #0a3d0a; overflow: hidden; transition: width 0.3s; }
.aside-header {
  height: 60px; display: flex; align-items: center; justify-content: center;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.logo-text { color: #fff; font-size: 18px; font-weight: 600; white-space: nowrap; }
.layout-aside .el-menu { border-right: none; }
.layout-header {
  display: flex; align-items: center; justify-content: space-between;
  background: #fff; border-bottom: 1px solid #e8e8e8; padding: 0 20px; height: 60px;
}
.header-left { display: flex; align-items: center; gap: 16px; }
.header-right { display: flex; align-items: center; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 4px 8px; border-radius: 6px; }
.user-info:hover { background: #f5f5f5; }
.username { font-size: 14px; color: #333; }
.layout-main { background: #f0f2f5; padding: 20px; overflow-y: auto; }
</style>
