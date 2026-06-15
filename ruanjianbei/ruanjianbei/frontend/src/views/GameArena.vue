<template>
  <div class="game-arena" :class="'theme-' + currentTheme">
    <!-- 动态背景层 -->
    <div class="game-bg">
      <div class="bg-gradient"></div>
      <div class="bg-pattern"></div>
      <div class="particles-container">
        <div v-for="i in 30" :key="'particle-'+i" class="particle" :style="getParticleStyle(i)"></div>
      </div>
      <div v-if="gameType === 'pk'" class="pk-bg-effects">
        <div class="energy-ring ring-1"></div>
        <div class="energy-ring ring-2"></div>
        <div class="energy-ring ring-3"></div>
      </div>
      <div v-if="gameType === 'collect'" class="honey-bg">
        <div v-for="i in 10" :key="'honey-bg-'+i" class="floating-honey" :style="getFloatingHoneyStyle(i)"></div>
      </div>
      <div v-if="gameType === 'tower'" class="tower-bg">
        <div class="matrix-rain">
          <span v-for="i in 20" :key="'matrix-'+i" class="matrix-char">{{ getRandomChar() }}</span>
        </div>
      </div>
      <div v-if="gameType === 'escape'" class="escape-bg">
        <div class="grass-layer"></div>
        <div class="clouds-bg">
          <div v-for="i in 5" :key="'cloud-bg-'+i" class="bg-cloud" :style="getCloudStyle(i)"></div>
        </div>
      </div>
      <div v-if="gameType === 'steal'" class="cheese-bg">
        <div v-for="i in 8" :key="'cheese-bg-'+i" class="floating-cheese" :style="getFloatingCheeseStyle(i)">🧀</div>
      </div>
    </div>

    <!-- 顶部信息栏 -->
    <div class="game-header">
      <div class="header-left">
        <button class="back-btn" @click="$router.push('/map')">← 返回地图</button>
        <div class="level-info">
          <span class="level-icon">{{ levelIcon }}</span>
          <span class="level-name">{{ currentLevel }}</span>
        </div>
      </div>
      <div class="header-center">
        <div class="game-title">{{ gameTitle }}</div>
      </div>
      <div class="header-right">
        <div class="score-display">
          <span class="score-icon">⭐</span>
          <span class="score-value">{{ score }}</span>
        </div>
        <div class="time-display" :class="{ warning: timeLeft <= 10 }">
          <span class="time-icon">⏱️</span>
          <span class="time-value">{{ formatTime(timeLeft) }}</span>
        </div>
      </div>
    </div>

    <!-- 游戏主区域 -->
    <div class="game-main">
      <!-- 模式1：竞技场PK -->
      <div v-if="gameType === 'pk'" class="pk-arena">
        <div class="battle-field">
          <!-- 玩家 -->
          <div class="combatant player" :class="{ attack: playerAttacking, hurt: playerHurt, shake: playerHurt }">
            <div class="combatant-glow"></div>
            <div class="combatant-avatar" :class="playerElement">
              <span class="avatar-emoji">{{ playerEmoji }}</span>
              <div class="avatar-aura" :class="playerElement"></div>
            </div>
            <div class="combatant-info">
              <div class="combatant-name">{{ playerName }}</div>
              <div class="hp-bar-container">
                <div class="hp-bar">
                  <div class="hp-fill" :style="{ width: (playerHP / maxPlayerHP * 100) + '%' }"></div>
                  <div class="hp-glow"></div>
                </div>
                <div class="hp-text">{{ playerHP }}/{{ maxPlayerHP }}</div>
              </div>
              <div class="combatant-stats">
                <span class="stat-item"><span>⚔️</span>{{ playerAttack }}</span>
                <span class="stat-item"><span>🛡️</span>{{ playerDefense }}</span>
              </div>
            </div>
          </div>

          <div class="battle-center">
            <div class="vs-container">
              <div class="vs-text">VS</div>
              <div class="vs-glow"></div>
            </div>
            <div class="turn-indicator">回合 {{ currentTurn }}</div>
            <div class="battle-effect" v-if="battleEffect" :class="battleEffect.type">
              <div class="effect-icon">{{ battleEffect.icon }}</div>
              <span class="effect-text">{{ battleEffect.text }}</span>
              <span class="effect-value">{{ battleEffect.value }}</span>
            </div>
            <div class="combo-display" v-if="combo > 1">
              <span class="combo-text">🔥 {{ combo }}连击!</span>
            </div>
          </div>

          <!-- 敌人 -->
          <div class="combatant enemy" :class="{ attack: enemyAttacking, hurt: enemyHurt, shake: enemyHurt }">
            <div class="combatant-glow enemy-glow"></div>
            <div class="combatant-avatar enemy-avatar" :class="enemyElement">
              <span class="avatar-emoji">{{ enemyEmoji }}</span>
              <div class="avatar-aura enemy-aura" :class="enemyElement"></div>
            </div>
            <div class="combatant-info">
              <div class="combatant-name enemy-name">{{ enemyName }}</div>
              <div class="hp-bar-container">
                <div class="hp-bar enemy-hp">
                  <div class="hp-fill enemy-fill" :style="{ width: (enemyHP / maxEnemyHP * 100) + '%' }"></div>
                  <div class="hp-glow"></div>
                </div>
                <div class="hp-text">{{ enemyHP }}/{{ maxEnemyHP }}</div>
              </div>
              <div class="combatant-stats">
                <span class="stat-item"><span>⚔️</span>{{ enemyAttack }}</span>
                <span class="stat-item"><span>🛡️</span>{{ enemyDefense }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 问答区域 -->
        <div class="quiz-section">
          <div class="question-box">
            <div class="question-type">📝 Python问答</div>
            <div class="question-text">{{ currentQuestion.text }}</div>
          </div>
          <div class="options-grid">
            <button
              v-for="(option, index) in currentQuestion.options"
              :key="index"
              class="option-btn"
              :class="{ selected: selectedOption === index, correct: showAnswer && index === currentQuestion.correct, wrong: showAnswer && selectedOption === index && index !== currentQuestion.correct }"
              :disabled="showAnswer"
              @click="selectOption(index)"
            >
              <span class="option-letter">{{ ['A', 'B', 'C', 'D'][index] }}</span>
              <span class="option-text">{{ option }}</span>
              <span class="option-glow"></span>
            </button>
          </div>
          <button
            class="attack-btn"
            :disabled="selectedOption === null || showAnswer"
            @click="executeAttack"
          >
            <span class="btn-icon">⚔️</span>
            <span class="btn-text">发动攻击</span>
            <span class="btn-glow"></span>
          </button>
        </div>
      </div>

      <!-- 模式2：蜂蜜收集 -->
      <div v-if="gameType === 'collect'" class="collect-game">
        <div class="collect-area">
          <div class="honey-pot-container">
            <div class="honey-pot">
              <div class="pot-body">
                <div class="pot-glow"></div>
                <div class="pot-progress" :style="{ height: (collectedHoney / targetHoney * 100) + '%' }"></div>
              </div>
              <div class="pot-steam" v-for="i in 3" :key="'steam-'+i" :style="{ animationDelay: i * 0.3 + 's' }"></div>
            </div>
            <div class="honey-counter">
              <span class="honey-icon">🍯</span>
              <span class="honey-count">{{ collectedHoney }} / {{ targetHoney }}</span>
              <div class="honey-progress-bar">
                <div class="honey-progress-fill" :style="{ width: (collectedHoney / targetHoney * 100) + '%' }"></div>
              </div>
            </div>
          </div>

          <div class="falling-honey">
            <div
              v-for="drop in honeyDrops"
              :key="drop.id"
              class="honey-drop"
              :style="{ left: drop.x + '%', animationDuration: drop.speed + 's', animationDelay: drop.delay + 's' }"
              @click="collectDrop(drop)"
            >
              <span class="drop-emoji">🍯</span>
              <div class="drop-glow"></div>
            </div>
          </div>

          <div class="bonus-area">
            <div v-if="bonusActive" class="bonus-badge">
              ⚡ 双倍蜂蜜时间！
            </div>
          </div>
        </div>

        <div class="quiz-section collect-quiz">
          <div class="question-box">
            <div class="question-type">💡 Python问答</div>
            <div class="question-text">{{ currentQuestion.text }}</div>
          </div>
          <div class="options-grid">
            <button
              v-for="(option, index) in currentQuestion.options"
              :key="index"
              class="option-btn"
              :class="{ correct: showAnswer && index === currentQuestion.correct, wrong: showAnswer && selectedOption === index && index !== currentQuestion.correct }"
              :disabled="showAnswer"
              @click="checkAnswer(index)"
            >
              <span class="option-letter">{{ ['A', 'B', 'C', 'D'][index] }}</span>
              <span class="option-text">{{ option }}</span>
            </button>
          </div>
        </div>
      </div>

      <!-- 模式3：机甲塔防 -->
      <div v-if="gameType === 'tower'" class="tower-defense">
        <div class="tower-map">
          <div class="map-grid">
            <div
              v-for="(cell, index) in towerMap"
              :key="index"
              class="map-cell"
              :class="[cell.type, { selected: selectedCell === index }]"
              @click="selectCell(index)"
            >
              <div v-if="cell.tower" class="tower" :class="cell.tower.type">
                <span class="tower-emoji">{{ getTowerEmoji(cell.tower) }}</span>
                <div class="tower-level">Lv.{{ cell.tower.level }}</div>
                <div class="tower-attack-animation" v-if="cell.tower.attacking"></div>
              </div>
              <div v-if="cell.enemy" class="enemy-mini" :class="{ hurt: cell.enemy.hurt }">
                <span>{{ cell.enemy.type === 'strong' ? '👹' : '👺' }}</span>
                <div class="mini-hp-bar">
                  <div class="mini-hp-fill" :style="{ width: cell.enemy.hp + '%' }"></div>
                </div>
              </div>
              <div v-if="cell.type === 'buildable' && !cell.tower" class="build-hint">
                <span>🏗️</span>
              </div>
            </div>
          </div>
        </div>

        <div class="tower-ui">
          <div class="tower-shop">
            <div class="shop-title">🏪 机甲商店</div>
            <div class="tower-items">
              <div
                v-for="tower in towerTypes"
                :key="tower.type"
                class="tower-item"
                :class="{ selected: selectedTower === tower.type }"
                @click="selectTowerType(tower.type)"
              >
                <span class="tower-emoji">{{ tower.emoji }}</span>
                <div class="tower-info">
                  <span class="tower-name">{{ tower.name }}</span>
                  <span class="tower-desc">{{ tower.desc }}</span>
                </div>
                <span class="tower-cost">💰{{ tower.cost }}</span>
              </div>
            </div>
          </div>

          <div class="game-stats">
            <div class="stat-item gold">
              <span>💰</span>
              <span>{{ gold }}</span>
            </div>
            <div class="stat-item lives">
              <span>❤️</span>
              <span>{{ lives }}</span>
            </div>
            <div class="stat-item wave">
              <span>⚔️</span>
              <span>波次 {{ currentWave }}</span>
            </div>
          </div>

          <button class="start-wave-btn" @click="startWave">🚀 开始波次</button>
        </div>

        <div class="quiz-section tower-quiz">
          <div class="question-box">
            <div class="question-type">💻 函数问答</div>
            <div class="question-text">{{ currentQuestion.text }}</div>
          </div>
          <div class="options-grid">
            <button
              v-for="(option, index) in currentQuestion.options"
              :key="index"
              class="option-btn"
              :class="{ correct: showAnswer && index === currentQuestion.correct, wrong: showAnswer && selectedOption === index && index !== currentQuestion.correct }"
              :disabled="showAnswer"
              @click="checkTowerAnswer(index)"
            >
              <span class="option-letter">{{ ['A', 'B', 'C', 'D'][index] }}</span>
              <span class="option-text">{{ option }}</span>
            </button>
          </div>
        </div>
      </div>

      <!-- 模式4：逃亡跑酷 -->
      <div v-if="gameType === 'escape'" class="escape-game">
        <div class="escape-track">
          <div class="track-background">
            <div class="track-line" v-for="i in 20" :key="'line-'+i" :style="{ left: i * 5 + '%' }"></div>
          </div>
          
          <div class="runner" :style="{ left: runnerPosition + '%' }">
            <div class="runner-emoji">{{ playerEmoji }}</div>
            <div class="runner-trail"></div>
            <div class="runner-speed" v-if="isRunning">
              <span>💨</span>
            </div>
          </div>

          <div class="obstacle" v-for="obs in obstacles" :key="obs.id" :style="{ left: obs.position + '%' }">
            <div class="obstacle-emoji">{{ obs.type === 'trap' ? '⚠️' : '🐺' }}</div>
            <div class="obstacle-glow"></div>
          </div>

          <div class="finish-line">
            <div class="finish-flag">🚩</div>
            <div class="finish-text">终点</div>
            <div class="finish-fireworks">
              <span v-for="i in 6" :key="'firework-'+i" class="firework" :style="{ animationDelay: i * 0.2 + 's' }"></span>
            </div>
          </div>

          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: runnerPosition + '%' }"></div>
            <div class="progress-marks">
              <span v-for="i in 10" :key="'mark-'+i" :style="{ left: i * 10 + '%' }">{{ i * 10 }}%</span>
            </div>
          </div>
        </div>

        <div class="quiz-section escape-quiz">
          <div class="question-box">
            <div class="question-type">🏃 逃跑问答</div>
            <div class="question-text">{{ currentQuestion.text }}</div>
          </div>
          <div class="options-grid">
            <button
              v-for="(option, index) in currentQuestion.options"
              :key="index"
              class="option-btn"
              :class="{ correct: showAnswer && index === currentQuestion.correct, wrong: showAnswer && selectedOption === index && index !== currentQuestion.correct }"
              :disabled="showAnswer"
              @click="checkEscapeAnswer(index)"
            >
              <span class="option-letter">{{ ['A', 'B', 'C', 'D'][index] }}</span>
              <span class="option-text">{{ option }}</span>
            </button>
          </div>
        </div>
      </div>

      <!-- 模式5：奶酪抢夺 -->
      <div v-if="gameType === 'steal'" class="steal-game">
        <div class="cheese-map">
          <div class="map-grid-bg">
            <div v-for="i in 20" :key="'grid-'+i" class="grid-cell"></div>
          </div>
          
          <div
            v-for="cheese in cheeses"
            :key="cheese.id"
            class="cheese-item"
            :class="{ collected: cheese.collected, 'enemy-collected': cheese.enemyCollected }"
            :style="{ left: cheese.x + '%', top: cheese.y + '%' }"
            @click="collectCheese(cheese)"
          >
            <span class="cheese-emoji">🧀</span>
            <div class="cheese-glow"></div>
            <div class="cheese-pulse" v-if="!cheese.collected && !cheese.enemyCollected"></div>
          </div>

          <div class="player-position" :style="{ left: playerPos.x + '%', top: playerPos.y + '%' }">
            <div class="player-icon">{{ playerEmoji }}</div>
            <div class="player-name">{{ playerName }}</div>
            <div class="player-velocity" v-if="playerMoving"></div>
          </div>
          <div class="enemy-position" :style="{ left: enemyPos.x + '%', top: enemyPos.y + '%' }">
            <div class="enemy-icon">{{ enemyEmoji }}</div>
            <div class="enemy-name">{{ enemyName }}</div>
            <div class="enemy-velocity" v-if="enemyMoving"></div>
          </div>
        </div>

        <div class="cheese-score">
          <div class="player-score" :class="{ leading: playerCheeses > enemyCheeses }">
            <span class="score-emoji">{{ playerEmoji }}</span>
            <span class="score-num">{{ playerCheeses }}</span>
            <div class="score-bar">
              <div class="score-fill player-fill" :style="{ height: (playerCheeses / 6 * 100) + '%' }"></div>
            </div>
          </div>
          <div class="vs-divider">
            <span>VS</span>
            <div class="vs-sparkles">✨</div>
          </div>
          <div class="enemy-score" :class="{ leading: enemyCheeses > playerCheeses }">
            <span class="score-emoji">{{ enemyEmoji }}</span>
            <span class="score-num">{{ enemyCheeses }}</span>
            <div class="score-bar">
              <div class="score-fill enemy-fill" :style="{ height: (enemyCheeses / 6 * 100) + '%' }"></div>
            </div>
          </div>
        </div>

        <div class="quiz-section steal-quiz">
          <div class="question-box">
            <div class="question-type">🧀 奶酪问答</div>
            <div class="question-text">{{ currentQuestion.text }}</div>
          </div>
          <div class="options-grid">
            <button
              v-for="(option, index) in currentQuestion.options"
              :key="index"
              class="option-btn"
              :class="{ correct: showAnswer && index === currentQuestion.correct, wrong: showAnswer && selectedOption === index && index !== currentQuestion.correct }"
              :disabled="showAnswer"
              @click="checkStealAnswer(index)"
            >
              <span class="option-letter">{{ ['A', 'B', 'C', 'D'][index] }}</span>
              <span class="option-text">{{ option }}</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- AI导师 -->
    <div class="ai-mentor" :class="{ expanded: showMentor }">
      <div class="mentor-toggle" @click="toggleMentor">
        <span class="mentor-avatar">🤖</span>
        <span class="mentor-badge" v-if="hasNewTip">!</span>
      </div>
      <div class="mentor-panel">
        <div class="mentor-header">
          <div class="mentor-title">{{ mentorName }}</div>
          <button class="mentor-close" @click="showMentor = false">✕</button>
        </div>
        <div class="mentor-content">
          <div class="mentor-text">{{ mentorMessage }}</div>
          <div class="mentor-actions">
            <button class="mentor-btn hint-btn" @click="getHint">💡 提示</button>
            <button class="mentor-btn explain-btn" @click="getExplanation">📖 讲解</button>
            <button class="mentor-btn skill-btn" @click="getSkillTip">⚡ 技能</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 游戏结束弹窗 -->
    <div v-if="gameOver" class="game-over-overlay">
      <div class="game-over-modal" :class="{ victory: isVictory }">
        <div class="result-particles">
          <div v-for="i in 20" :key="'result-particle-'+i" class="result-particle" :style="getResultParticleStyle(i)"></div>
        </div>
        <div class="result-icon">{{ isVictory ? '🎉' : '😢' }}</div>
        <h2>{{ isVictory ? '胜利！' : '失败！' }}</h2>
        <p class="result-message">{{ resultMessage }}</p>
        <div class="final-stats">
          <div class="stat-row">
            <span class="stat-label">得分</span>
            <span class="stat-value">{{ score }}</span>
          </div>
          <div class="stat-row">
            <span class="stat-label">金币</span>
            <span class="stat-value">+{{ goldReward }}</span>
          </div>
          <div class="stat-row" v-if="combo > 1">
            <span class="stat-label">最高连击</span>
            <span class="stat-value">{{ combo }}x</span>
          </div>
        </div>
        <div class="result-buttons">
          <button class="btn-retry" @click="restartGame">🔄 重新挑战</button>
          <button class="btn-map" @click="$router.push('/map')">🗺️ 返回地图</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { audioManager } from '../utils/audioManager';
const route = useRoute();
const router = useRouter();
// 游戏状态
const gameType = ref(route.query.game_type || 'pk');
const currentLevel = ref(route.query.node_name || '游戏关卡');
const score = ref(0);
const timeLeft = ref(60);
const gameOver = ref(false);
const isVictory = ref(false);
const resultMessage = ref('');
const goldReward = ref(0);
const mentorName = ref('PyMaster AI导师');
const mentorMessage = ref('准备好开始游戏了吗？');
const showMentor = ref(false);
const hasNewTip = ref(true);
// 主题配置
const currentTheme = computed(() => {
 const themes = {
 pk: 'magic',
 collect: 'bears',
 tower: 'fruit',
 escape: 'sheep',
 steal: 'catmouse'
 };
 return themes[gameType.value] || 'magic';
});
const levelIcon = computed(() => {
 const icons = {
 pk: '⚔️',
 collect: '🍯',
 tower: '🏰',
 escape: '🏃',
 steal: '🧀'
 };
 return icons[gameType.value] || '🎮';
});
const gameTitle = computed(() => {
 const titles = {
 pk: '竞技场对决',
 collect: '蜂蜜收集大作战',
 tower: '机甲塔防战',
 escape: '羊村大逃亡',
 steal: '奶酪抢夺战'
 };
 return titles[gameType.value] || '游戏';
});
// 通用问答数据
const questions = [
 { text: '以下哪种方式可以正确创建一个包含1到5的列表？', options: ['list(1,2,3,4,5)', '[1,2,3,4,5]', '(1,2,3,4,5)', 'range(1-5)'], correct: 1 },
 { text: 'Python中，以下哪个关键字用于定义函数？', options: ['func', 'function', 'def', 'define'], correct: 2 },
 { text: '以下哪个不是Python的基本数据类型？', options: ['int', 'float', 'string', 'array'], correct: 3 },
 { text: 'if语句的条件表达式应该返回什么类型的值？', options: ['int', 'str', 'bool', 'list'], correct: 2 },
 { text: '以下哪个方法可以向列表末尾添加元素？', options: ['add()', 'append()', 'push()', 'insert()'], correct: 1 },
 { text: 'Python中，字典的键必须是什么类型？', options: ['只能是字符串', '只能是数字', '必须是不可变的', '可以是任意类型'], correct: 2 },
 { text: '以下哪个是Python的注释符号？', options: ['//', '/* */', '#', '--'], correct: 2 },
 { text: 'for循环中，range(5)会生成哪些数字？', options: ['1-5', '0-5', '0-4', '1-4'], correct: 2 },
 { text: '以下哪个关键字用于跳出循环？', options: ['exit', 'break', 'stop', 'quit'], correct: 1 },
 { text: 'Python中，如何检查变量的数据类型？', options: ['type()', 'typeof()', 'getType()', 'checkType()'], correct: 0 }
];
const currentQuestion = ref(questions[0]);
const selectedOption = ref(null);
const showAnswer = ref(false);
// PK模式
const playerName = ref(route.query.hero_name || '玩家');
const playerEmoji = ref(route.query.hero_emoji || '🐱');
const playerHP = ref(parseInt(route.query.hero_hp) || 100);
const maxPlayerHP = ref(playerHP.value);
const playerAttack = ref(parseInt(route.query.hero_attack) || 20);
const playerDefense = ref(parseInt(route.query.hero_defense) || 10);
const playerElement = ref(route.query.hero_element || 'fire');
const playerAttacking = ref(false);
const playerHurt = ref(false);
const enemyName = ref(route.query.boss_name || '敌人');
const enemyEmoji = ref(route.query.boss_emoji || '👹');
const enemyHP = ref(100);
const maxEnemyHP = ref(100);
const enemyAttack = ref(15);
const enemyDefense = ref(8);
const enemyElement = ref('dark');
const enemyAttacking = ref(false);
const enemyHurt = ref(false);
const currentTurn = ref(1);
const battleEffect = ref(null);
const combo = ref(0);
// 收集模式
const collectedHoney = ref(0);
const targetHoney = ref(10);
const honeyDrops = ref([]);
const bonusActive = ref(false);
// 塔防模式
const towerMap = ref([]);
const towerTypes = ref([
 { type: 'fire', name: '火焰塔', emoji: '🔥', cost: 50, damage: 20, desc: '高伤害单体攻击' },
 { type: 'ice', name: '冰霜塔', emoji: '❄️', cost: 80, damage: 15, desc: '减速敌人', slow: true },
 { type: 'lightning', name: '雷电塔', emoji: '⚡', cost: 100, damage: 30, desc: '远程范围攻击', range: 'long' }
]);
const selectedTower = ref(null);
const selectedCell = ref(null);
const gold = ref(200);
const lives = ref(10);
const currentWave = ref(1);
const enemies = ref([]);
// 逃亡模式
const runnerPosition = ref(0);
const obstacles = ref([]);
const isRunning = ref(false);
// 抢夺模式
const cheeses = ref([]);
const playerCheeses = ref(0);
const enemyCheeses = ref(0);
const playerPos = ref({ x: 10, y: 50 });
const enemyPos = ref({ x: 90, y: 50 });
const playerMoving = ref(false);
const enemyMoving = ref(false);
let gameTimer = null;
let honeyTimer = null;
let waveTimer = null;
onMounted(() => {
 initGame();
 startTimer();
});
onUnmounted(() => {
 if (gameTimer)
 clearInterval(gameTimer);
 if (honeyTimer)
 clearInterval(honeyTimer);
 if (waveTimer)
 clearInterval(waveTimer);
});
function initGame() {
 if (gameType.value === 'collect') {
 initCollectMode();
 }
 else if (gameType.value === 'tower') {
 initTowerMode();
 }
 else if (gameType.value === 'escape') {
 initEscapeMode();
 }
 else if (gameType.value === 'steal') {
 initStealMode();
 }
 loadQuestion();
}
function initCollectMode() {
 honeyDrops.value = [];
 for (let i = 0; i < 5; i++) {
 addHoneyDrop();
 }
 honeyTimer = setInterval(() => {
 if (honeyDrops.value.length < 8) {
 addHoneyDrop();
 }
 }, 1500);
}
function addHoneyDrop() {
 const drop = {
 id: Date.now() + Math.random(),
 x: 10 + Math.random() * 80,
 speed: 2 + Math.random() * 2,
 delay: Math.random() * 0.5,
 value: bonusActive.value ? 2 : 1
 };
 honeyDrops.value.push(drop);
 setTimeout(() => {
 honeyDrops.value = honeyDrops.value.filter(d => d.id !== drop.id);
 }, drop.speed * 1000);
}
function initTowerMode() {
 towerMap.value = [];
 for (let i = 0; i < 20; i++) {
 towerMap.value.push({ type: i % 5 === 0 || i % 5 === 4 ? 'path' : 'buildable', tower: null, enemy: null });
 }
}
function initEscapeMode() {
 obstacles.value = [];
 for (let i = 0; i < 3; i++) {
 obstacles.value.push({ id: i, position: 30 + i * 25, type: Math.random() > 0.5 ? 'trap' : 'enemy' });
 }
}
function initStealMode() {
 cheeses.value = [];
 for (let i = 0; i < 12; i++) {
 cheeses.value.push({
 id: i,
 x: 15 + (i % 4) * 22,
 y: 20 + Math.floor(i / 4) * 30,
 collected: false,
 enemyCollected: false
 });
 }
}
function startTimer() {
 gameTimer = setInterval(() => {
 timeLeft.value--;
 if (timeLeft.value <= 0) {
 endGame(false);
 }
 }, 1000);
}
function formatTime(seconds) {
 const mins = Math.floor(seconds / 60);
 const secs = seconds % 60;
 return `${mins}:${secs.toString().padStart(2, '0')}`;
}
function loadQuestion() {
 const randomIndex = Math.floor(Math.random() * questions.length);
 currentQuestion.value = questions[randomIndex];
 selectedOption.value = null;
 showAnswer.value = false;
}
// 粒子效果
function getParticleStyle(i) {
 const colors = ['#ff6b35', '#4ecdc4', '#67c23a', '#ffd93d', '#6c5ce7', '#f093fb'];
 return {
 left: Math.random() * 100 + '%',
 top: Math.random() * 100 + '%',
 width: 3 + Math.random() * 5 + 'px',
 height: 3 + Math.random() * 5 + 'px',
 background: colors[i % colors.length],
 animationDelay: Math.random() * 5 + 's',
 animationDuration: 3 + Math.random() * 4 + 's'
 };
}
function getFloatingHoneyStyle(i) {
 return {
 left: 5 + i * 11 + '%',
 animationDelay: i * 0.5 + 's',
 animationDuration: 4 + Math.random() * 3 + 's'
 };
}
function getCloudStyle(i) {
 return {
 left: 10 + i * 20 + '%',
 animationDelay: i * 2 + 's'
 };
}
function getFloatingCheeseStyle(i) {
 return {
 left: 5 + i * 13 + '%',
 animationDelay: i * 0.8 + 's',
 animationDuration: 5 + Math.random() * 3 + 's'
 };
}
function getRandomChar() {
 const chars = 'PYTHONJSAVASCRIPTCODING1234567890';
 return chars[Math.floor(Math.random() * chars.length)];
}
function getResultParticleStyle(i) {
 const colors = ['#ffd700', '#ff6b35', '#4ecdc4', '#67c23a', '#ffd93d'];
 return {
 '--x': (Math.random() - 0.5) * 400 + 'px',
 '--y': (Math.random() - 0.5) * 400 + 'px',
 background: colors[i % colors.length],
 animationDelay: i * 0.05 + 's'
 };
}
// PK模式
function selectOption(index) {
 selectedOption.value = index;
}
function executeAttack() {
 if (selectedOption.value === null || showAnswer.value)
 return;
 showAnswer.value = true;
 if (selectedOption.value === currentQuestion.value.correct) {
 combo.value++;
 audioManager.playAttack();
 playerAttacking.value = true;
 enemyHurt.value = true;
 const critMultiplier = Math.random() > 0.8 ? 1.5 : 1;
 const baseDamage = playerAttack.value - enemyDefense.value;
 const randomBonus = Math.floor(Math.random() * 10);
 const totalDamage = baseDamage * critMultiplier + randomBonus;
 const damage = Math.round(Math.max(10, totalDamage));
 enemyHP.value = Math.max(0, enemyHP.value - damage);
 score.value += damage;
 battleEffect.value = {
 text: critMultiplier > 1 ? '暴击！' : '攻击成功！',
 value: '-' + damage,
 type: 'success',
 icon: critMultiplier > 1 ? '💥' : '⚔️'
 };
 setTimeout(() => {
 playerAttacking.value = false;
 enemyHurt.value = false;
 battleEffect.value = null;
 if (enemyHP.value <= 0) {
 endGame(true);
 }
 else {
 enemyTurn();
 }
 }, 800);
 }
 else {
 combo.value = 0;
 audioManager.playHit();
 playerHurt.value = true;
 enemyAttacking.value = true;
 const damage = Math.max(5, enemyAttack.value - playerDefense.value + Math.floor(Math.random() * 5));
 playerHP.value = Math.max(0, playerHP.value - damage);
 battleEffect.value = {
 text: '攻击失败！',
 value: '-' + damage,
 type: 'error',
 icon: '💔'
 };
 setTimeout(() => {
 playerHurt.value = false;
 enemyAttacking.value = false;
 battleEffect.value = null;
 if (playerHP.value <= 0) {
 endGame(false);
 }
 else {
 currentTurn.value++;
 loadQuestion();
 }
 }, 800);
 }
}
function enemyTurn() {
 setTimeout(() => {
 audioManager.playMonsterHit();
 playerHurt.value = true;
 enemyAttacking.value = true;
 const damage = Math.max(5, enemyAttack.value - playerDefense.value + Math.floor(Math.random() * 5));
 playerHP.value = Math.max(0, playerHP.value - damage);
 battleEffect.value = {
 text: '敌人反击！',
 value: '-' + damage,
 type: 'error',
 icon: '⚔️'
 };
 setTimeout(() => {
 playerHurt.value = false;
 enemyAttacking.value = false;
 battleEffect.value = null;
 if (playerHP.value <= 0) {
 endGame(false);
 }
 else {
 currentTurn.value++;
 loadQuestion();
 }
 }, 800);
 }, 400);
}
// 收集模式
function collectDrop(drop) {
 if (!showAnswer.value)
 return;
 collectedHoney.value += drop.value;
 honeyDrops.value = honeyDrops.value.filter(d => d.id !== drop.id);
 audioManager.playCoin();
 if (collectedHoney.value >= targetHoney.value) {
 endGame(true);
 }
}
function checkAnswer(index) {
 if (showAnswer.value)
 return;
 showAnswer.value = true;
 if (index === currentQuestion.value.correct) {
 score.value += 10;
 collectedHoney.value += bonusActive.value ? 3 : 2;
 audioManager.playPowerup();
 if (collectedHoney.value >= targetHoney.value) {
 endGame(true);
 }
 }
 setTimeout(() => {
 loadQuestion();
 }, 1500);
}
// 塔防模式
function selectCell(index) {
 selectedCell.value = index;
}
function selectTowerType(type) {
 selectedTower.value = type;
}
function placeTower(index) {
 if (!selectedTower.value)
 return;
 const cell = towerMap.value[index];
 if (cell.type !== 'buildable' || cell.tower)
 return;
 const tower = towerTypes.value.find(t => t.type === selectedTower.value);
 if (gold.value < tower.cost)
 return;
 gold.value -= tower.cost;
 cell.tower = { type: selectedTower.value, level: 1, attacking: false };
 audioManager.playPowerup();
}
function startWave() {
 currentWave.value++;
 // 生成敌人
 for (let i = 0; i < currentWave.value; i++) {
 setTimeout(() => {
 const startIndex = 0;
 if (towerMap.value[startIndex].enemy)
 return;
 towerMap.value[startIndex].enemy = { type: i === 0 && currentWave.value > 2 ? 'strong' : 'normal', hp: 100 };
 moveEnemies();
 }, i * 500);
 }
}
function moveEnemies() {
 const interval = setInterval(() => {
 let enemiesExist = false;
 for (let i = towerMap.value.length - 1; i >= 0; i--) {
 if (towerMap.value[i].enemy) {
 enemiesExist = true;
 if (i === towerMap.value.length - 1) {
 // 到达终点
 lives.value--;
 towerMap.value[i].enemy = null;
 if (lives.value <= 0) {
 clearInterval(interval);
 endGame(false);
 }
 }
 else {
 // 移动敌人
 if (!towerMap.value[i + 1].enemy && towerMap.value[i + 1].type === 'path') {
 towerMap.value[i + 1].enemy = towerMap.value[i].enemy;
 towerMap.value[i].enemy = null;
 }
 }
 }
 }
 if (!enemiesExist) {
 clearInterval(interval);
 }
 }, 1000);
}
function checkTowerAnswer(index) {
 if (showAnswer.value)
 return;
 showAnswer.value = true;
 if (index === currentQuestion.value.correct) {
 score.value += 10;
 gold.value += 30;
 audioManager.playCoin();
 }
 setTimeout(() => {
 loadQuestion();
 }, 1500);
}
function getTowerEmoji(type) {
 const tower = towerTypes.value.find(t => t.type === type);
 return tower?.emoji || '🏰';
}
// 逃亡模式
function checkEscapeAnswer(index) {
 if (showAnswer.value)
 return;
 showAnswer.value = true;
 if (index === currentQuestion.value.correct) {
 score.value += 10;
 isRunning.value = true;
 runnerPosition.value = Math.min(100, runnerPosition.value + 15);
 audioManager.playPowerup();
 setTimeout(() => { isRunning.value = false; }, 500);
 if (runnerPosition.value >= 100) {
 endGame(true);
 }
 }
 else {
 runnerPosition.value = Math.max(0, runnerPosition.value - 5);
 audioManager.playHit();
 }
 setTimeout(() => {
 loadQuestion();
 }, 1500);
}
// 抢夺模式
function collectCheese(cheese) {
 if (cheese.collected || cheese.enemyCollected || !showAnswer.value)
 return;
 cheese.collected = true;
 playerCheeses.value++;
 playerMoving.value = true;
 audioManager.playCoin();
 setTimeout(() => {
 playerMoving.value = false;
 // 敌人随机收集
 const uncollected = cheeses.value.filter(c => !c.collected && !c.enemyCollected);
 if (uncollected.length > 0) {
 const randomCheese = uncollected[Math.floor(Math.random() * uncollected.length)];
 randomCheese.enemyCollected = true;
 enemyCheeses.value++;
 }
 checkWinCondition();
 }, 300);
}
function checkStealAnswer(index) {
 if (showAnswer.value)
 return;
 showAnswer.value = true;
 if (index === currentQuestion.value.correct) {
 score.value += 10;
 playerPos.value.x = Math.min(85, playerPos.value.x + 8);
 playerMoving.value = true;
 audioManager.playPowerup();
 setTimeout(() => { playerMoving.value = false; }, 300);
 }
 else {
 enemyPos.value.x = Math.max(10, enemyPos.value.x - 5);
 enemyMoving.value = true;
 audioManager.playHit();
 setTimeout(() => { enemyMoving.value = false; }, 300);
 }
 setTimeout(() => {
 loadQuestion();
 }, 1500);
}
function checkWinCondition() {
 const remaining = cheeses.value.filter(c => !c.collected && !c.enemyCollected);
 if (remaining.length === 0) {
 endGame(playerCheeses.value > enemyCheeses.value);
 }
}
function endGame(victory) {
 gameOver.value = true;
 isVictory.value = victory;
 goldReward.value = victory ? 100 + score.value : 50;
 if (victory) {
 audioManager.playVictory();
 resultMessage.value = getVictoryMessage();
 }
 else {
 audioManager.playFail();
 resultMessage.value = getFailureMessage();
 }
 if (gameTimer)
 clearInterval(gameTimer);
 if (honeyTimer)
 clearInterval(honeyTimer);
 if (waveTimer)
 clearInterval(waveTimer);
}
function getVictoryMessage() {
 const messages = {
 pk: '太棒了！你击败了敌人！',
 collect: '恭喜！你收集了足够的蜂蜜！',
 tower: '完美防守！敌人被击退了！',
 escape: '成功逃亡！你安全到达终点！',
 steal: '你抢到了最多的奶酪！胜利！'
 };
 return messages[gameType.value] || '胜利！';
}
function getFailureMessage() {
 const messages = {
 pk: '战斗失败了，再接再厉！',
 collect: '时间到了，蜂蜜不够！',
 tower: '基地被摧毁了！',
 escape: '被抓住了！下次要更快！',
 steal: '敌人抢到更多奶酪！'
 };
 return messages[gameType.value] || '失败了...';
}
function restartGame() {
 gameOver.value = false;
 score.value = 0;
 timeLeft.value = 60;
 combo.value = 0;
 playerHP.value = maxPlayerHP.value;
 enemyHP.value = maxEnemyHP.value;
 collectedHoney.value = 0;
 playerCheeses.value = 0;
 enemyCheeses.value = 0;
 runnerPosition.value = 0;
 currentTurn.value = 1;
 gold.value = 200;
 lives.value = 10;
 initGame();
 startTimer();
}
function toggleMentor() {
 showMentor.value = !showMentor.value;
 hasNewTip.value = false;
}
function getHint() {
 mentorMessage.value = '提示：仔细阅读题目，回忆Python基础知识！';
}
function getExplanation() {
 mentorMessage.value = '这道题考察的是' + currentQuestion.value.text.substring(0, 10) + '相关知识...';
}
function getSkillTip() {
 mentorMessage.value = '技能提示：合理使用技能可以获得战斗优势！';
}
</script>

<style scoped>
.game-arena {
  min-height: 100vh;
  background: linear-gradient(180deg, #0a0a1a 0%, #1a1a3a 100%);
  position: relative;
  overflow: hidden;
  color: #fff;
}

.theme-bears { background: linear-gradient(180deg, #0a1a0a 0%, #1a2a1a 100%); }
.theme-fruit { background: linear-gradient(180deg, #1a0a10 0%, #2a1a1a 100%); }
.theme-sheep { background: linear-gradient(180deg, #0a101a 0%, #1a202a 100%); }
.theme-catmouse { background: linear-gradient(180deg, #1a150a 0%, #2a2015 100%); }

/* 背景效果 */
.game-bg {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}

.bg-gradient {
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 50% 80%, rgba(102, 126, 234, 0.1), transparent 60%);
}

.bg-pattern {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(102, 126, 234, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(102, 126, 234, 0.03) 1px, transparent 1px);
  background-size: 40px 40px;
}

.particles-container {
  position: absolute;
  inset: 0;
}

.particle {
  position: absolute;
  border-radius: 50%;
  animation: float-particle linear infinite;
}

@keyframes float-particle {
  0% { transform: translateY(100vh) rotate(0deg); opacity: 0; }
  10% { opacity: 0.8; }
  90% { opacity: 0.8; }
  100% { transform: translateY(-10vh) rotate(360deg); opacity: 0; }
}

/* PK背景特效 */
.pk-bg-effects {
  position: absolute;
  inset: 0;
}

.energy-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  border: 2px solid rgba(102, 126, 234, 0.3);
  border-radius: 50%;
  animation: ring-pulse linear infinite;
}

.ring-1 { width: 300px; height: 300px; animation-duration: 3s; }
.ring-2 { width: 450px; height: 450px; animation-duration: 4s; animation-delay: 0.5s; }
.ring-3 { width: 600px; height: 600px; animation-duration: 5s; animation-delay: 1s; }

@keyframes ring-pulse {
  0% { transform: translate(-50%, -50%) scale(0.8); opacity: 0.8; }
  50% { transform: translate(-50%, -50%) scale(1); opacity: 0.3; }
  100% { transform: translate(-50%, -50%) scale(0.8); opacity: 0.8; }
}

/* 蜂蜜背景 */
.honey-bg {
  position: absolute;
  inset: 0;
}

.floating-honey {
  position: absolute;
  top: -20px;
  font-size: 20px;
  animation: honey-float ease-in-out infinite;
}

@keyframes honey-float {
  0%, 100% { transform: translateY(0) rotate(-10deg); }
  50% { transform: translateY(-20px) rotate(10deg); }
}

/* 塔防背景 */
.tower-bg {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.3);
}

.matrix-rain {
  position: absolute;
  inset: 0;
  display: flex;
  flex-wrap: wrap;
  padding: 20px;
}

.matrix-char {
  color: rgba(103, 194, 58, 0.3);
  font-family: monospace;
  font-size: 14px;
  animation: matrix-flicker 2s ease-in-out infinite;
}

@keyframes matrix-flicker {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.8; }
}

/* 逃亡背景 */
.escape-bg {
  position: absolute;
  inset: 0;
}

.grass-layer {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100px;
  background: linear-gradient(180deg, transparent, rgba(45, 90, 39, 0.3));
}

.clouds-bg {
  position: absolute;
  top: 20%;
  left: 0;
  right: 0;
}

.bg-cloud {
  position: absolute;
  width: 80px;
  height: 40px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  animation: cloud-drift linear infinite;
  animation-duration: 20s;
}

@keyframes cloud-drift {
  0% { transform: translateX(-100px); }
  100% { transform: translateX(100vw); }
}

/* 奶酪背景 */
.cheese-bg {
  position: absolute;
  inset: 0;
}

.floating-cheese {
  position: absolute;
  font-size: 30px;
  animation: cheese-bounce ease-in-out infinite;
}

@keyframes cheese-bounce {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(5deg); }
}

/* 顶部信息栏 */
.game-header {
  position: relative;
  z-index: 10;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 25px;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(102, 126, 234, 0.2);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.back-btn {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.15);
}

.level-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.level-icon { font-size: 20px; }
.level-name { font-size: 14px; font-weight: 600; }

.header-center .game-title {
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(135deg, #ffd93d, #ff6b35);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.score-display, .time-display {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 15px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 20px;
}

.time-display.warning {
  background: rgba(245, 108, 108, 0.3);
  animation: pulse 1s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.score-value, .time-value { font-weight: 700; }

/* 游戏主区域 */
.game-main {
  position: relative;
  z-index: 5;
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

/* PK模式 */
.pk-arena {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.battle-field {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 20px;
  border: 1px solid rgba(102, 126, 234, 0.3);
  position: relative;
}

.combatant {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  transition: all 0.3s;
}

.combatant.attack { animation: attack-animation 0.5s ease-out; }
.combatant.hurt { animation: hurt-animation 0.3s ease-out; }
.combatant.shake { animation: shake-animation 0.3s ease-out; }

@keyframes attack-animation {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(30px) scale(1.1); }
}

@keyframes hurt-animation {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-10px); }
  75% { transform: translateX(10px); }
}

@keyframes shake-animation {
  0%, 100% { transform: translateX(0); }
  20%, 60% { transform: translateX(-5px); }
  40%, 80% { transform: translateX(5px); }
}

.combatant-glow {
  position: absolute;
  width: 150px;
  height: 150px;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.3), transparent);
  animation: glow-pulse 2s ease-in-out infinite;
}

.enemy-glow {
  background: radial-gradient(circle, rgba(245, 108, 108, 0.3), transparent);
}

@keyframes glow-pulse {
  0%, 100% { opacity: 0.5; }
  50% { opacity: 1; }
}

.combatant-avatar {
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2));
  border-radius: 50%;
  border: 3px solid rgba(102, 126, 234, 0.5);
  position: relative;
}

.combatant-avatar.fire { border-color: #ff6b35; background: rgba(255, 107, 53, 0.2); }
.combatant-avatar.water { border-color: #4ecdc4; background: rgba(78, 205, 196, 0.2); }
.combatant-avatar.grass { border-color: #67c23a; background: rgba(103, 194, 58, 0.2); }

.enemy-avatar {
  background: linear-gradient(135deg, rgba(245, 108, 108, 0.2), rgba(118, 75, 162, 0.2));
  border-color: rgba(245, 108, 108, 0.5);
}

.avatar-emoji { 
  font-size: 60px; 
  z-index: 2;
  position: relative;
}

.avatar-aura {
  position: absolute;
  inset: -10px;
  border-radius: 50%;
  animation: aura-rotate 3s linear infinite;
  opacity: 0.5;
}

.avatar-aura.fire { background: radial-gradient(circle, rgba(255, 107, 53, 0.3), transparent); }
.avatar-aura.water { background: radial-gradient(circle, rgba(78, 205, 196, 0.3), transparent); }
.avatar-aura.grass { background: radial-gradient(circle, rgba(103, 194, 58, 0.3), transparent); }

.enemy-aura {
  background: radial-gradient(circle, rgba(245, 108, 108, 0.3), transparent);
}

@keyframes aura-rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.combatant-info {
  text-align: center;
}

.combatant-name {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 8px;
}

.enemy-name { color: #f56c6c; }

.hp-bar-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.hp-bar {
  width: 150px;
  height: 12px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 6px;
  overflow: hidden;
  position: relative;
}

.hp-fill {
  height: 100%;
  background: linear-gradient(90deg, #67c23a, #4cae4c);
  transition: width 0.5s ease;
}

.enemy-fill {
  background: linear-gradient(90deg, #f56c6c, #ff7b7b);
}

.hp-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  animation: hp-shine 2s linear infinite;
}

@keyframes hp-shine {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.hp-text {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
}

.combatant-stats {
  display: flex;
  gap: 15px;
  margin-top: 8px;
  font-size: 13px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.battle-center {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  padding: 20px 30px;
}

.vs-container {
  position: relative;
}

.vs-text {
  font-size: 32px;
  font-weight: 700;
  color: #f59e0b;
  text-shadow: 0 0 20px rgba(245, 158, 11, 0.5);
}

.vs-glow {
  position: absolute;
  inset: -10px;
  background: radial-gradient(circle, rgba(245, 158, 11, 0.3), transparent);
  animation: vs-pulse 1s ease-in-out infinite;
}

@keyframes vs-pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); opacity: 0.5; }
}

.turn-indicator {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.battle-effect {
  display: flex;
  flex-direction: column;
  align-items: center;
  animation: effect-pop 0.5s ease-out;
  padding: 15px;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 12px;
}

.battle-effect.success { border: 1px solid rgba(103, 194, 58, 0.5); }
.battle-effect.error { border: 1px solid rgba(245, 108, 108, 0.5); }

.effect-icon { font-size: 24px; }

@keyframes effect-pop {
  0% { transform: scale(0); opacity: 0; }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); opacity: 1; }
}

.effect-text {
  font-size: 18px;
  font-weight: 700;
  color: #67c23a;
}

.battle-effect.error .effect-text { color: #f56c6c; }

.effect-value {
  font-size: 24px;
  font-weight: 700;
  color: #f59e0b;
}

.combo-display {
  animation: combo-pop 0.3s ease-out;
}

.combo-text {
  font-size: 16px;
  font-weight: 700;
  color: #ff6b35;
  text-shadow: 0 0 10px rgba(255, 107, 53, 0.5);
}

/* 问答区域 */
.quiz-section {
  background: rgba(0, 0, 0, 0.4);
  border-radius: 16px;
  padding: 25px;
  border: 1px solid rgba(102, 126, 234, 0.2);
}

.question-box {
  margin-bottom: 20px;
}

.question-type {
  font-size: 14px;
  color: #f59e0b;
  margin-bottom: 10px;
}

.question-text {
  font-size: 18px;
  font-weight: 500;
  line-height: 1.6;
}

.options-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.option-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 20px;
  background: rgba(255, 255, 255, 0.05);
  border: 2px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.option-btn:hover:not(:disabled) {
  background: rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
}

.option-btn.selected {
  background: rgba(102, 126, 234, 0.3);
  border-color: #667eea;
}

.option-btn.correct {
  background: rgba(103, 194, 58, 0.2);
  border-color: #67c23a;
}

.option-btn.wrong {
  background: rgba(245, 108, 108, 0.2);
  border-color: #f56c6c;
}

.option-btn:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

.option-letter {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  font-weight: 700;
  font-size: 14px;
}

.option-text {
  flex: 1;
  text-align: left;
}

.option-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), transparent);
  opacity: 0;
  transition: opacity 0.3s;
}

.option-btn:hover .option-glow {
  opacity: 1;
}

.attack-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 15px 40px;
  background: linear-gradient(135deg, #f59e0b, #d97706);
  border: none;
  border-radius: 12px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
  margin: 0 auto;
}

.attack-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 0 20px rgba(245, 158, 11, 0.5);
}

.attack-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.2), transparent);
  animation: btn-shine 2s linear infinite;
}

@keyframes btn-shine {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

/* 收集模式 */
.collect-game {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.collect-area {
  position: relative;
  height: 300px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 16px;
  border: 1px solid rgba(103, 194, 58, 0.3);
  overflow: hidden;
}

.honey-pot-container {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.honey-pot {
  position: relative;
  width: 100px;
  height: 120px;
}

.pot-body {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  border-radius: 10px 10px 20px 20px;
  position: relative;
  overflow: hidden;
}

.pot-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.2), transparent);
}

.pot-progress {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(251, 191, 36, 0.8);
  transition: height 0.5s ease;
}

.pot-steam {
  position: absolute;
  top: -20px;
  left: 50%;
  width: 20px;
  height: 20px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  animation: steam-rise 1s ease-out infinite;
}

@keyframes steam-rise {
  0% { transform: translateY(0) scale(1); opacity: 0.5; }
  100% { transform: translateY(-30px) scale(1.5); opacity: 0; }
}

.honey-counter {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 20px;
}

.honey-icon { font-size: 24px; }
.honey-count { font-size: 18px; font-weight: 700; }

.honey-progress-bar {
  width: 150px;
  height: 8px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 4px;
  overflow: hidden;
}

.honey-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #fbbf24, #f59e0b);
  transition: width 0.5s ease;
}

.falling-honey {
  position: absolute;
  inset: 0;
}

.honey-drop {
  position: absolute;
  top: -30px;
  cursor: pointer;
  animation: honey-fall linear forwards;
}

@keyframes honey-fall {
  0% { transform: translateY(0) rotate(0deg); }
  100% { transform: translateY(350px) rotate(360deg); }
}

.drop-emoji { font-size: 28px; }

.drop-glow {
  position: absolute;
  inset: -5px;
  background: radial-gradient(circle, rgba(251, 191, 36, 0.5), transparent);
  border-radius: 50%;
}

.bonus-area {
  position: absolute;
  top: 20px;
  right: 20px;
}

.bonus-badge {
  padding: 10px 20px;
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  border-radius: 20px;
  color: #1a1a2e;
  font-weight: 700;
  animation: bonus-pulse 0.5s ease-in-out infinite;
}

@keyframes bonus-pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

/* 塔防模式 */
.tower-defense {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.tower-map {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 16px;
  padding: 20px;
  border: 1px solid rgba(103, 194, 58, 0.3);
}

.map-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 10px;
}

.map-cell {
  aspect-ratio: 1;
  background: rgba(103, 194, 58, 0.1);
  border: 1px solid rgba(103, 194, 58, 0.2);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

.map-cell:hover {
  background: rgba(103, 194, 58, 0.2);
}

.map-cell.path {
  background: rgba(139, 90, 43, 0.3);
  border-color: rgba(139, 90, 43, 0.5);
}

.map-cell.selected {
  border-color: #667eea;
  box-shadow: 0 0 10px rgba(102, 126, 234, 0.5);
}

.tower {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.tower-emoji { font-size: 32px; }
.tower-level { font-size: 12px; color: #f59e0b; font-weight: 700; }

.tower-attack-animation {
  position: absolute;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.3), transparent);
  animation: tower-attack 0.5s ease-out;
}

@keyframes tower-attack {
  0% { transform: scale(0.5); opacity: 1; }
  100% { transform: scale(2); opacity: 0; }
}

.enemy-mini {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.enemy-mini span { font-size: 24px; }

.mini-hp-bar {
  width: 40px;
  height: 4px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
  overflow: hidden;
}

.mini-hp-fill {
  height: 100%;
  background: linear-gradient(90deg, #f56c6c, #ff7b7b);
  transition: width 0.3s ease;
}

.build-hint {
  opacity: 0.5;
  font-size: 24px;
}

.tower-ui {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.tower-shop {
  flex: 1;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 12px;
  padding: 15px;
}

.shop-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 15px;
}

.tower-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.tower-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 2px solid transparent;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.tower-item:hover {
  background: rgba(255, 255, 255, 0.1);
}

.tower-item.selected {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.1);
}

.tower-emoji { font-size: 28px; }

.tower-info {
  flex: 1;
}

.tower-name {
  font-size: 14px;
  font-weight: 600;
  display: block;
}

.tower-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.tower-cost {
  font-size: 14px;
  font-weight: 700;
  color: #fbbf24;
}

.game-stats {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.game-stats .stat-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 10px;
}

.game-stats .stat-item.gold span:last-child { color: #fbbf24; }
.game-stats .stat-item.lives span:last-child { color: #f56c6c; }
.game-stats .stat-item.wave span:last-child { color: #67c23a; }

.start-wave-btn {
  padding: 15px 30px;
  background: linear-gradient(135deg, #67c23a, #5eb838);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.start-wave-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 0 15px rgba(103, 194, 58, 0.5);
}

/* 逃亡模式 */
.escape-game {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.escape-track {
  position: relative;
  height: 200px;
  background: linear-gradient(180deg, rgba(45, 90, 39, 0.2), rgba(60, 120, 50, 0.3));
  border-radius: 16px;
  overflow: hidden;
}

.track-background {
  position: absolute;
  inset: 0;
  background: repeating-linear-gradient(
    90deg,
    rgba(255, 255, 255, 0.03) 0px,
    rgba(255, 255, 255, 0.03) 50px,
    rgba(255, 255, 255, 0.01) 50px,
    rgba(255, 255, 255, 0.01) 100px
  );
}

.track-line {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 2px;
  background: rgba(255, 255, 255, 0.1);
}

.runner {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  transition: left 0.5s ease;
  z-index: 10;
}

.runner-emoji {
  font-size: 48px;
  animation: runner-bounce 0.3s ease-in-out infinite;
}

@keyframes runner-bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.runner-trail {
  position: absolute;
  left: -20px;
  top: 50%;
  transform: translateY(-50%);
  width: 20px;
  height: 10px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3));
  border-radius: 5px;
}

.runner-speed {
  position: absolute;
  right: -25px;
  top: -10px;
  font-size: 20px;
  animation: speed-float 0.3s ease-in-out infinite;
}

@keyframes speed-float {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(5px); }
}

.obstacle {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
}

.obstacle-emoji {
  font-size: 36px;
  animation: obstacle-shake 0.5s ease-in-out infinite;
}

@keyframes obstacle-shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-3px); }
  75% { transform: translateX(3px); }
}

.obstacle-glow {
  position: absolute;
  inset: -10px;
  background: radial-gradient(circle, rgba(245, 108, 108, 0.3), transparent);
  border-radius: 50%;
}

.finish-line {
  position: absolute;
  right: 20px;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.finish-flag {
  font-size: 40px;
  animation: flag-wave 0.5s ease-in-out infinite;
}

@keyframes flag-wave {
  0%, 100% { transform: rotate(-10deg); }
  50% { transform: rotate(10deg); }
}

.finish-text {
  font-size: 14px;
  font-weight: 700;
  color: #fbbf24;
}

.finish-fireworks {
  position: absolute;
  top: -30px;
  left: 50%;
  transform: translateX(-50%);
}

.firework {
  position: absolute;
  width: 8px;
  height: 8px;
  background: #ffd700;
  border-radius: 50%;
  animation: firework-pop 1s ease-out infinite;
}

@keyframes firework-pop {
  0% { transform: translateY(0) scale(1); opacity: 1; }
  100% { transform: translateY(-50px) scale(0); opacity: 0; }
}

.progress-bar {
  position: absolute;
  bottom: 15px;
  left: 20px;
  right: 20px;
  height: 8px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #67c23a, #4cae4c);
  transition: width 0.5s ease;
}

.progress-marks {
  position: absolute;
  inset: 0;
}

.progress-marks span {
  position: absolute;
  bottom: -20px;
  font-size: 10px;
  color: rgba(255, 255, 255, 0.5);
}

/* 抢夺模式 */
.steal-game {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.cheese-map {
  position: relative;
  height: 300px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 16px;
  border: 1px solid rgba(251, 191, 36, 0.3);
  overflow: hidden;
}

.map-grid-bg {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  grid-template-rows: repeat(4, 1fr);
  height: 100%;
}

.grid-cell {
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.cheese-item {
  position: absolute;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  z-index: 5;
}

.cheese-emoji {
  font-size: 32px;
  animation: cheese-spin 3s linear infinite;
}

@keyframes cheese-spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.cheese-glow {
  position: absolute;
  inset: -8px;
  background: radial-gradient(circle, rgba(251, 191, 36, 0.4), transparent);
  border-radius: 50%;
}

.cheese-pulse {
  position: absolute;
  inset: -15px;
  border: 2px solid rgba(251, 191, 36, 0.5);
  border-radius: 50%;
  animation: cheese-pulse-animation 1.5s ease-out infinite;
}

@keyframes cheese-pulse-animation {
  0% { transform: scale(1); opacity: 1; }
  100% { transform: scale(1.5); opacity: 0; }
}

.cheese-item.collected {
  opacity: 0.3;
  pointer-events: none;
}

.cheese-item.collected .cheese-emoji {
  animation: none;
  filter: hue-rotate(120deg);
}

.cheese-item.enemy-collected {
  opacity: 0.3;
  pointer-events: none;
}

.cheese-item.enemy-collected .cheese-emoji {
  animation: none;
  filter: hue-rotate(0deg) saturate(0);
}

.player-position, .enemy-position {
  position: absolute;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  transition: all 0.3s;
  z-index: 10;
}

.player-icon, .enemy-icon {
  font-size: 40px;
}

.player-name, .enemy-name {
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 10px;
}

.enemy-name { color: #f56c6c; }

.player-velocity, .enemy-velocity {
  position: absolute;
  width: 30px;
  height: 5px;
  background: rgba(103, 194, 58, 0.5);
  border-radius: 3px;
  animation: velocity-pulse 0.3s ease-out;
}

.enemy-velocity { background: rgba(245, 108, 108, 0.5); }

@keyframes velocity-pulse {
  0% { transform: scaleX(0); }
  50% { transform: scaleX(1); }
  100% { transform: scaleX(0); }
}

.cheese-score {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 30px;
  padding: 20px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 16px;
}

.player-score, .enemy-score {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 15px 30px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  transition: all 0.3s;
}

.player-score.leading {
  background: rgba(103, 194, 58, 0.2);
  border: 2px solid #67c23a;
}

.enemy-score.leading {
  background: rgba(245, 108, 108, 0.2);
  border: 2px solid #f56c6c;
}

.score-emoji { font-size: 36px; }
.score-num { font-size: 28px; font-weight: 700; }

.score-bar {
  width: 40px;
  height: 60px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  flex-direction: column-reverse;
}

.score-fill {
  width: 100%;
  transition: height 0.5s ease;
}

.player-fill { background: linear-gradient(180deg, #67c23a, #4cae4c); }
.enemy-fill { background: linear-gradient(180deg, #f56c6c, #ff7b7b); }

.vs-divider {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.vs-divider span {
  font-size: 24px;
  font-weight: 700;
  color: #f59e0b;
}

.vs-sparkles {
  font-size: 16px;
  animation: sparkles-pulse 0.5s ease-in-out infinite;
}

@keyframes sparkles-pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* AI导师 */
.ai-mentor {
  position: fixed;
  right: 20px;
  bottom: 20px;
  z-index: 100;
}

.mentor-toggle {
  position: relative;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.5);
  transition: all 0.3s;
}

.mentor-toggle:hover {
  transform: scale(1.1);
}

.mentor-avatar {
  font-size: 28px;
}

.mentor-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  width: 20px;
  height: 20px;
  background: #f56c6c;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  animation: badge-pulse 1s ease-in-out infinite;
}

@keyframes badge-pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

.mentor-panel {
  position: absolute;
  bottom: 70px;
  right: 0;
  width: 320px;
  background: rgba(20, 20, 40, 0.95);
  border-radius: 16px;
  border: 1px solid rgba(102, 126, 234, 0.3);
  overflow: hidden;
  transform: translateY(20px);
  opacity: 0;
  visibility: hidden;
  transition: all 0.3s;
}

.ai-mentor.expanded .mentor-panel {
  transform: translateY(0);
  opacity: 1;
  visibility: visible;
}

.mentor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: rgba(102, 126, 234, 0.1);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.mentor-title {
  font-size: 16px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.mentor-close {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.7);
  font-size: 20px;
  cursor: pointer;
}

.mentor-content {
  padding: 20px;
}

.mentor-text {
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 20px;
  color: rgba(255, 255, 255, 0.9);
}

.mentor-actions {
  display: flex;
  gap: 10px;
}

.mentor-btn {
  flex: 1;
  padding: 10px 15px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
}

.mentor-btn:hover {
  background: rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.5);
}

/* 游戏结束弹窗 */
.game-over-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 200;
  animation: overlay-fade 0.3s ease-out;
}

@keyframes overlay-fade {
  0% { opacity: 0; }
  100% { opacity: 1; }
}

.game-over-modal {
  position: relative;
  background: linear-gradient(180deg, #1a1a2e, #16213e);
  border-radius: 24px;
  padding: 40px;
  text-align: center;
  max-width: 400px;
  width: 90%;
  border: 2px solid rgba(245, 158, 11, 0.3);
  animation: modal-pop 0.5s ease-out;
}

.game-over-modal.victory {
  border-color: rgba(103, 194, 58, 0.5);
  box-shadow: 0 0 50px rgba(103, 194, 58, 0.3);
}

@keyframes modal-pop {
  0% { transform: scale(0.5); opacity: 0; }
  50% { transform: scale(1.1); }
  100% { transform: scale(1); opacity: 1; }
}

.result-particles {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.result-particle {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  animation: result-explode 1s ease-out forwards;
}

@keyframes result-explode {
  0% { transform: translate(-50%, -50%) scale(1); opacity: 1; }
  100% { transform: translate(var(--x), var(--y)) scale(0); opacity: 0; }
}

.result-icon {
  font-size: 80px;
  margin-bottom: 20px;
  animation: icon-bounce 0.5s ease-out;
}

@keyframes icon-bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

.game-over-modal h2 {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 10px;
}

.game-over-modal.victory h2 {
  color: #67c23a;
}

.game-over-modal:not(.victory) h2 {
  color: #f56c6c;
}

.result-message {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 25px;
}

.final-stats {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 30px;
}

.stat-row {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #fbbf24;
}

.result-buttons {
  display: flex;
  gap: 15px;
}

.btn-retry, .btn-map {
  flex: 1;
  padding: 15px 25px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-retry {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  border: none;
  color: #fff;
}

.btn-retry:hover {
  transform: scale(1.05);
  box-shadow: 0 0 20px rgba(245, 158, 11, 0.5);
}

.btn-map {
  background: rgba(255, 255, 255, 0.1);
  border: 2px solid rgba(255, 255, 255, 0.2);
  color: #fff;
}

.btn-map:hover {
  background: rgba(255, 255, 255, 0.15);
}
</style>