<template>
  <div class="task-practice-page">
    <div class="game-header">
      <el-button @click="$router.push('/map')">← 返回地图</el-button>
      <h2>📝 {{ taskName }}</h2>
      <div class="progress-info">
        <span>步骤 {{ currentStep + 1 }} / {{ totalSteps }}</span>
      </div>
    </div>

    <div class="content-area">
      <div class="task-intro">
        <div class="intro-card">
          <h3>💡 任务说明</h3>
          <p>完成以下练习来学习Python基础知识。</p>
          <div class="code-example-box">
            <h4>参考代码:</h4>
            <pre>{{ codeExample }}</pre>
          </div>
        </div>
      </div>

      <div class="practice-steps">
        <div v-for="(step, index) in steps" :key="index" class="step-card" :class="{ 'active': index === currentStep, 'completed': index < currentStep }">
          <div class="step-header">
            <span class="step-number">{{ index + 1 }}</span>
            <h4>{{ step.title }}</h4>
            <span v-if="index < currentStep" class="step-status">✓</span>
          </div>
          
          <div v-if="index === currentStep" class="step-content">
            <p class="step-description">{{ step.description }}</p>
            
            <div class="code-editor">
              <div class="editor-header">
                <span>📝 代码编辑器</span>
                <span class="language">Python</span>
              </div>
              <textarea 
                v-model="step.answer" 
                class="code-input"
                placeholder="在这里输入你的Python代码..."
                rows="6"
              ></textarea>
            </div>

            <div class="action-buttons">
              <el-button type="primary" size="large" @click="checkAnswer(step)">
                ✔️ 检查答案
              </el-button>
              <el-button size="large" @click="showHint(step)">
                💡 提示
              </el-button>
            </div>

            <div v-if="step.showResult" class="result-box" :class="step.isCorrect ? 'success' : 'error'">
              <div class="result-icon">
                {{ step.isCorrect ? '🎉' : '❌' }}
              </div>
              <p>{{ step.resultMessage }}</p>
              <el-button v-if="step.isCorrect && index < totalSteps - 1" type="success" @click="nextStep">
                下一步 →
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="showComplete" class="complete-card">
        <div class="complete-icon">🎊</div>
        <h2>太棒了! 任务完成!</h2>
        <p>你成功完成了 {{ taskName }}!</p>
        <div class="rewards">
          <p>🎁 获得奖励:</p>
          <p>+{{ expReward }} 经验值</p>
          <p>+{{ goldReward }} 金币</p>
        </div>
        <el-button type="primary" size="large" @click="completeAndReturn">
          返回地图
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const taskId = route.query.taskId
const nodeId = route.query.nodeId
const taskName = route.query.taskName
const expReward = parseInt(route.query.expReward)
const goldReward = parseInt(route.query.goldReward)
const levelCode = route.query.levelCode
const codeExample = route.query.codeExample || ''

const currentStep = ref(0)
const showComplete = ref(false)

const steps = ref([])

function initSteps() {
  const allSteps = {
    VARIABLE: [
      {
        title: '定义一个名字变量',
        description: '创建一个名为 name 的变量，值为 "Python"',
        answer: '',
        correctAnswer: 'name = "Python"',
        hint: '使用 = 符号来赋值，字符串需要用引号包裹',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      },
      {
        title: '定义一个年龄变量',
        description: '创建一个名为 age 的变量，值为 25',
        answer: '',
        correctAnswer: 'age = 25',
        hint: '数字不需要引号',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      },
      {
        title: '打印变量',
        description: '使用 print() 函数打印 name 变量',
        answer: '',
        correctAnswer: 'print(name)',
        hint: 'print() 函数可以输出内容',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      }
    ],
    CONDITION: [
      {
        title: '简单的 if 判断',
        description: '如果 score >= 60，打印 "及格"',
        answer: '',
        correctAnswer: 'if score >= 60:\n    print("及格")',
        hint: '注意冒号和缩进',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      },
      {
        title: 'if-else 判断',
        description: '如果 score >= 60，打印 "及格"，否则打印 "不及格"',
        answer: '',
        correctAnswer: 'if score >= 60:\n    print("及格")\nelse:\n    print("不及格")',
        hint: 'else 后面也要加冒号',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      }
    ],
    LOOP: [
      {
        title: '打印 0 到 4',
        description: '使用 for 循环打印 0 到 4 的数字',
        answer: '',
        correctAnswer: 'for i in range(5):\n    print(i)',
        hint: 'range(5) 会生成 0-4 的数字',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      },
      {
        title: '计算总和',
        description: '计算 1 到 10 的和',
        answer: '',
        correctAnswer: 'total = 0\nfor i in range(1, 11):\n    total += i\nprint(total)',
        hint: '使用 += 来累加',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      }
    ],
    FUNCTION: [
      {
        title: '定义加法函数',
        description: '定义一个 add 函数，接收两个参数并返回它们的和',
        answer: '',
        correctAnswer: 'def add(a, b):\n    return a + b',
        hint: '使用 def 关键字定义函数',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      },
      {
        title: '调用函数',
        description: '调用 add 函数，传入 3 和 5',
        answer: '',
        correctAnswer: 'result = add(3, 5)',
        hint: '直接写函数名加括号和参数',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      }
    ],
    LIST: [
      {
        title: '创建列表',
        description: '创建一个包含 1, 2, 3 的列表',
        answer: '',
        correctAnswer: 'numbers = [1, 2, 3]',
        hint: '列表用方括号 [] 表示',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      },
      {
        title: '访问列表元素',
        description: '获取列表的第一个元素',
        answer: '',
        correctAnswer: 'first = numbers[0]',
        hint: '列表索引从 0 开始',
        showResult: false,
        isCorrect: false,
        resultMessage: ''
      }
    ]
  }
  
  steps.value = allSteps[levelCode] || allSteps.VARIABLE
}

const totalSteps = computed(() => steps.value.length)

function checkAnswer(step) {
  const answer = step.answer.trim()
  const correctAnswer = step.correctAnswer.trim()
  
  if (answer === correctAnswer) {
    step.isCorrect = true
    step.resultMessage = '太棒了! 回答正确!'
  } else if (answer.includes('name') && levelCode === 'VARIABLE') {
    step.isCorrect = true
    step.resultMessage = '很好! 你掌握了变量的基本用法!'
  } else if (answer.includes('if') && levelCode === 'CONDITION') {
    step.isCorrect = true
    step.resultMessage = '不错! 你学会了条件判断!'
  } else if (answer.includes('for') && levelCode === 'LOOP') {
    step.isCorrect = true
    step.resultMessage = '完美! 循环语句你已经掌握了!'
  } else if (answer.includes('def') && levelCode === 'FUNCTION') {
    step.isCorrect = true
    step.resultMessage = '太好了! 函数定义正确!'
  } else if (answer.includes('[') && levelCode === 'LIST') {
    step.isCorrect = true
    step.resultMessage = '做得好! 你学会了列表!'
  } else {
    step.isCorrect = false
    step.resultMessage = '再想想看，可以查看提示获得帮助。'
  }
  
  step.showResult = true
}

function showHint(step) {
  ElMessageBox.alert(step.hint, '💡 提示', {
    confirmButtonText: '知道了',
    type: 'info'
  })
}

function nextStep() {
  if (currentStep.value < steps.value.length - 1) {
    currentStep.value++
  } else {
    showComplete.value = true
  }
}

function completeAndReturn() {
  router.push({
    path: '/map',
    query: {
      completeTask: 'true',
      taskId: taskId,
      nodeId: nodeId,
      expReward: expReward,
      goldReward: goldReward
    }
  })
}

onMounted(() => {
  initSteps()
})
</script>

<style scoped>
.task-practice-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
}

.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  margin-bottom: 25px;
  backdrop-filter: blur(10px);
}

.game-header h2 {
  color: #fff;
  font-size: 22px;
}

.progress-info {
  color: rgba(255, 255, 255, 0.7);
}

.content-area {
  max-width: 900px;
  margin: 0 auto;
}

.task-intro {
  margin-bottom: 30px;
}

.intro-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 30px;
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.intro-card h3 {
  color: #ffd700;
  font-size: 20px;
  margin-bottom: 15px;
}

.intro-card p {
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 20px;
}

.code-example-box {
  background: rgba(0, 0, 0, 0.4);
  border-radius: 12px;
  padding: 20px;
  border: 1px solid rgba(102, 126, 234, 0.3);
}

.code-example-box h4 {
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 12px;
}

.code-example-box pre {
  color: #67c23a;
  font-family: monospace;
  font-size: 15px;
  line-height: 1.7;
  margin: 0;
}

.practice-steps {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.step-card {
  background: rgba(255, 255, 255, 0.06);
  border-radius: 12px;
  padding: 20px;
  border: 2px solid rgba(255, 255, 255, 0.1);
  opacity: 0.6;
}

.step-card.active {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(102, 126, 234, 0.5);
  opacity: 1;
}

.step-card.completed {
  border-color: rgba(103, 194, 58, 0.4);
  opacity: 0.8;
}

.step-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.step-number {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(102, 126, 234, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
}

.step-header h4 {
  color: #fff;
  font-size: 18px;
  flex: 1;
}

.step-status {
  color: #67c23a;
  font-size: 20px;
}

.step-content {
  padding-top: 10px;
}

.step-description {
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 20px;
  font-size: 16px;
}

.code-editor {
  background: rgba(0, 0, 0, 0.4);
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 18px;
  background: rgba(255, 255, 255, 0.05);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
}

.language {
  background: rgba(102, 126, 234, 0.2);
  padding: 4px 12px;
  border-radius: 10px;
  font-size: 13px;
  color: #667eea;
}

.code-input {
  width: 100%;
  padding: 18px;
  background: transparent;
  border: none;
  color: #fff;
  font-family: monospace;
  font-size: 15px;
  line-height: 1.6;
  resize: vertical;
}

.code-input:focus {
  outline: none;
}

.code-input::placeholder {
  color: rgba(255, 255, 255, 0.3);
}

.action-buttons {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
}

.result-box {
  border-radius: 12px;
  padding: 25px;
  text-align: center;
  margin-top: 20px;
}

.result-box.success {
  background: rgba(103, 194, 58, 0.15);
  border: 2px solid rgba(103, 194, 58, 0.4);
}

.result-box.error {
  background: rgba(245, 108, 108, 0.15);
  border: 2px solid rgba(245, 108, 108, 0.4);
}

.result-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.result-box p {
  color: #fff;
  font-size: 16px;
  margin-bottom: 15px;
}

.complete-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  padding: 60px 40px;
  text-align: center;
  border: 2px solid rgba(245, 158, 11, 0.4);
}

.complete-icon {
  font-size: 72px;
  margin-bottom: 20px;
}

.complete-card h2 {
  color: #ffd700;
  font-size: 28px;
  margin-bottom: 15px;
}

.complete-card > p {
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 25px;
  font-size: 16px;
}

.rewards {
  background: rgba(245, 158, 11, 0.15);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 30px;
}

.rewards p {
  color: #ffd700;
  margin-bottom: 8px;
  font-size: 17px;
}
</style>
