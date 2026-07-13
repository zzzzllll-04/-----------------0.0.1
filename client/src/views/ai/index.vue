<template>
  <div class="ai-chat-page">
    <!-- 左侧：对话区 -->
    <div class="chat-main">
      <div class="chat-header">
        <h3>🤖 AI 农技助手</h3>
        <el-tag :type="aiOnline ? 'success' : 'warning'" size="small" effect="dark">
          {{ aiOnline ? 'DeepSeek 在线' : '本地知识库' }}
        </el-tag>
        <span class="header-sub">基于大模型的智能农业技术服务</span>
      </div>

      <!-- 消息列表 -->
      <div class="chat-messages" ref="msgContainer">
        <div v-if="messages.length === 0" class="welcome-area">
          <div class="welcome-icon">🌾</div>
          <h2>欢迎使用 AI 农技助手</h2>
          <p>我可以帮您解答小麦/玉米种植、病虫害防治、智能灌溉、土壤施肥等问题</p>
          <div class="quick-questions">
            <span class="quick-label">💡 快速提问：</span>
            <el-tag
              v-for="q in quickQuestions"
              :key="q"
              class="quick-tag"
              @click="sendQuick(q)"
              effect="plain"
            >{{ q }}</el-tag>
          </div>
        </div>

        <div
          v-for="(msg, idx) in messages"
          :key="idx"
          class="msg-row"
          :class="msg.role"
        >
          <div class="msg-avatar">
            {{ msg.role === 'user' ? '👤' : '🤖' }}
          </div>
          <div class="msg-bubble" :class="msg.role">
            <div class="msg-content" v-html="renderMarkdown(msg.content)" />
            <div class="msg-time">{{ msg.time }}</div>
          </div>
        </div>

        <!-- 打字指示器 -->
        <div v-if="streaming" class="msg-row assistant">
          <div class="msg-avatar">🤖</div>
          <div class="msg-bubble assistant">
            <div class="msg-content" v-html="renderMarkdown(streamingText || '思考中...')" />
            <span class="typing-cursor">|</span>
          </div>
        </div>
      </div>

      <!-- 输入区 -->
      <div class="chat-input-area">
        <el-input
          v-model="inputText"
          type="textarea"
          :rows="2"
          placeholder="输入您的农业技术问题，例如：小麦蚜虫怎么防治？"
          :disabled="streaming"
          @keydown.enter.exact="sendMessage"
          resize="none"
        />
        <div class="input-actions">
          <el-switch
            v-model="enableSearch"
            size="small"
            active-text="🔍 联网搜索"
            inactive-text="本地"
            :disabled="streaming"
          />
          <span class="input-hint">Enter发送</span>
          <el-button
            type="primary"
            :icon="streaming ? 'VideoPause' : 'Promotion'"
            @click="sendMessage"
            :loading="streaming"
            :disabled="!inputText.trim()"
          >
            {{ streaming ? '回复中...' : '发送' }}
          </el-button>
          <el-button v-if="streaming" type="danger" plain @click="stopStreaming" size="small">停止</el-button>
        </div>
      </div>
    </div>

    <!-- 右侧：信息面板 -->
    <div class="chat-sidebar">
      <div class="sidebar-card">
        <h4>📊 系统概况</h4>
        <div class="stat-row" v-if="aiStatus">
          <span>地块数量</span><b>{{ aiStatus.farmlandCount || 0 }}</b>
        </div>
        <div class="stat-row" v-if="aiStatus">
          <span>设备总量</span><b>{{ aiStatus.deviceCount || 0 }}</b>
        </div>
        <div class="stat-row" v-if="aiStatus">
          <span>在线设备</span><b style="color:#52c41a">{{ aiStatus.onlineDeviceCount || 0 }}</b>
        </div>
        <div class="stat-row" v-if="aiStatus">
          <span>病虫害知识</span><b>{{ aiStatus.pestKnowledgeCount || 0 }}条</b>
        </div>
      </div>

      <div class="sidebar-card">
        <h4>💬 对话技巧</h4>
        <ul class="tips-list">
          <li>尽量具体描述问题，如作物、症状、面积</li>
          <li>可以追问细节，如"具体用什么药？"</li>
          <li>输入"清空"可重置对话</li>
        </ul>
      </div>

      <div class="sidebar-card">
        <h4>🔗 快捷入口</h4>
        <el-button size="small" @click="$router.push('/reference/climate')" style="margin:3px">气候数据</el-button>
        <el-button size="small" @click="$router.push('/pest')" style="margin:3px">病虫害监测</el-button>
        <el-button size="small" @click="$router.push('/farmland')" style="margin:3px">农田管理</el-button>
        <el-button size="small" @click="$router.push('/iot/device')" style="margin:3px">设备管理</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, onUnmounted } from 'vue'
import { getAiStatus } from '@/api/ai'

const messages = ref([])
const inputText = ref('')
const streaming = ref(false)
const streamingText = ref('')
const aiOnline = ref(false)
const aiStatus = ref(null)
const msgContainer = ref(null)
const enableSearch = ref(false)  // 联网搜索开关
let abortCtrl = null

const quickQuestions = [
  '小麦蚜虫怎么防治？',
  '玉米什么时候播种最合适？',
  '高标准农田建设标准是什么？',
  '土壤墒情传感器怎么用？',
  '商丘现在什么作物该收获了？',
  '智能灌溉比漫灌省多少水？'
]

function renderMarkdown(text) {
  if (!text) return ''
  return text
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\n\n/g, '</p><p>')
    .replace(/\n• /g, '\n<li>')
    .replace(/\n(?=\w)/g, '<br>')
    .replace(/\n/g, '')
    .replace(/<li>/g, '<br>• ')
}

async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || streaming.value) return

  if (text === '清空' || text === '清空对话' || text === '重置') {
    messages.value = []
    inputText.value = ''
    return
  }

  messages.value.push({
    role: 'user',
    content: text,
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  })
  inputText.value = ''
  await scrollBottom()

  // 准备历史记录（最近10轮）
  const history = messages.value.slice(-20).map(m => ({
    role: m.role === 'user' ? 'user' : 'assistant',
    content: m.content
  }))

  // 开始流式请求
  streaming.value = true
  streamingText.value = ''
  abortCtrl = new AbortController()

  try {
    const resp = await fetch('/api/v1/ai/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify({
        message: text,
        conversationId: 'web-' + Date.now(),
        history: history.slice(0, -1),
        enableSearch: enableSearch.value
      }),
      signal: abortCtrl.signal
    })

    const reader = resp.body.getReader()
    const decoder = new TextDecoder()
    let fullText = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value, { stream: true })
      // SSE格式: data:xxx 或纯文本
      const lines = chunk.split('\n')
      for (const line of lines) {
        let text = line
        if (line.startsWith('data:')) text = line.substring(5).trim()
        if (text && text !== '[DONE]') {
          fullText += text
          streamingText.value = fullText
        }
      }
    }

    // 完成，添加到消息列表
    messages.value.push({
      role: 'assistant',
      content: fullText,
      time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    })
  } catch (e) {
    if (e.name !== 'AbortError') {
      // 降级：使用同步接口
      try {
        const resp = await fetch('/api/v1/ai/chat', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${localStorage.getItem('token')}`
          },
          body: JSON.stringify({
            message: text,
            history: history.slice(0, -1),
            enableSearch: enableSearch.value
          })
        })
        const json = await resp.json()
        const reply = json.data?.reply || '抱歉，AI服务暂时不可用。'
        messages.value.push({
          role: 'assistant',
          content: reply,
          time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
        })
      } catch {
        messages.value.push({
          role: 'assistant',
          content: '抱歉，AI服务暂时不可用。请检查后端服务是否正常运行。',
          time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
        })
      }
    }
  } finally {
    streaming.value = false
    streamingText.value = ''
    abortCtrl = null
    await scrollBottom()
  }
}

function sendQuick(q) {
  inputText.value = q
  sendMessage()
}

function stopStreaming() {
  if (abortCtrl) {
    abortCtrl.abort()
    // 保存已接收的部分内容
    if (streamingText.value) {
      messages.value.push({
        role: 'assistant',
        content: streamingText.value + '\n\n*[已中断]*',
        time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
      })
    }
    streaming.value = false
    streamingText.value = ''
  }
}

async function scrollBottom() {
  await nextTick()
  const el = msgContainer.value
  if (el) el.scrollTop = el.scrollHeight
}

onMounted(async () => {
  try {
    const res = await getAiStatus()
    aiStatus.value = res.data
    aiOnline.value = res.data?.model?.includes('DeepSeek') || false
  } catch { /* ignore */ }
})

// 支持Shift+Enter换行已在textarea默认行为中
</script>

<style scoped>
.ai-chat-page {
  display: flex; gap: 16px; height: calc(100vh - 140px);
}

/* ========== 左侧主聊天区 ========== */
.chat-main {
  flex: 1; display: flex; flex-direction: column;
  background: #fff; border-radius: 12px; overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,.06);
}
.chat-header {
  padding: 14px 20px; border-bottom: 1px solid #f0f0f0;
  display: flex; align-items: center; gap: 10px;
}
.chat-header h3 { margin: 0; font-size: 17px; }
.header-sub { color: #999; font-size: 12px; margin-left: auto; }

/* 消息区 */
.chat-messages {
  flex: 1; overflow-y: auto; padding: 16px 20px;
  background: #fafbfc;
}
.welcome-area { text-align: center; padding: 50px 20px; }
.welcome-icon { font-size: 56px; margin-bottom: 12px; }
.welcome-area h2 { font-size: 22px; color: #333; margin: 0 0 8px; }
.welcome-area p { color: #888; margin: 0 0 20px; }
.quick-questions { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; align-items: center; }
.quick-label { color: #999; font-size: 12px; }
.quick-tag { cursor: pointer; transition: all .2s; }
.quick-tag:hover { background: #1890ff; color: #fff; border-color: #1890ff; }

/* 消息行 */
.msg-row { display: flex; gap: 10px; margin-bottom: 16px; align-items: flex-start; }
.msg-row.user { flex-direction: row-reverse; }
.msg-avatar { font-size: 28px; line-height: 1; flex-shrink: 0; }
.msg-bubble {
  max-width: 75%; padding: 10px 14px; border-radius: 12px;
  line-height: 1.65; font-size: 14px; position: relative;
}
.msg-bubble.user { background: #1890ff; color: #fff; border-bottom-right-radius: 4px; }
.msg-bubble.assistant { background: #fff; border: 1px solid #e8e8e8; border-bottom-left-radius: 4px; }
.msg-bubble.assistant :deep(p) { margin: 4px 0; }
.msg-bubble.assistant :deep(strong) { color: #333; }
.msg-content { word-break: break-word; }
.msg-time { font-size: 10px; opacity: 0.6; margin-top: 4px; text-align: right; }

/* 打字光标 */
.typing-cursor { animation: blink 1s infinite; color: #1890ff; font-weight: bold; }
@keyframes blink { 0%,100%{opacity:1} 50%{opacity:0} }

/* 输入区 */
.chat-input-area { padding: 12px 20px; border-top: 1px solid #f0f0f0; background: #fff; }
.chat-input-area :deep(.el-textarea__inner) { border-radius: 8px; }
.input-actions { display: flex; align-items: center; justify-content: flex-end; gap: 10px; margin-top: 8px; }
.input-hint { font-size: 11px; color: #bbb; margin-right: auto; }

/* ========== 右侧面板 ========== */
.chat-sidebar { width: 240px; flex-shrink: 0; display: flex; flex-direction: column; gap: 12px; }
.sidebar-card {
  background: #fff; border-radius: 10px; padding: 14px 16px;
  box-shadow: 0 1px 6px rgba(0,0,0,.05);
}
.sidebar-card h4 { margin: 0 0 10px; font-size: 14px; color: #333; }
.stat-row { display: flex; justify-content: space-between; font-size: 13px; margin: 6px 0; color: #666; }
.stat-row b { color: #333; }
.tips-list { margin: 0; padding-left: 18px; font-size: 12px; color: #888; line-height: 1.8; }

@media (max-width: 768px) {
  .ai-chat-page { flex-direction: column; height: auto; }
  .chat-sidebar { width: 100%; flex-direction: row; flex-wrap: wrap; gap: 8px; }
  .sidebar-card { flex: 1; min-width: 140px; }
}
</style>
