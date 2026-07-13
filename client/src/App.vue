<script setup>
import { onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

onMounted(async () => {
  // 如果有 Token 但无用户信息，自动获取
  if (userStore.token && !userStore.userInfo) {
    const info = await userStore.fetchCurrentUser()
    if (!info) {
      // Token 失效，跳转登录
      if (route.name !== 'Login') {
        router.push({ name: 'Login' })
      }
    }
  }
})
</script>

<template>
  <router-view />
</template>
