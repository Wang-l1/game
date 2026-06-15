import { ref } from 'vue'

class AudioManager {
  constructor() {
    this.audioContext = null
    this.sounds = {}
    this.masterVolume = ref(0.7)
    this.sfxVolume = ref(0.8)
    this.musicVolume = ref(0.5)
    this.enabled = ref(true)
    this.init()
  }

  init() {
    try {
      this.audioContext = new (window.AudioContext || window.webkitAudioContext)()
    } catch (e) {
      console.warn('Web Audio API not supported')
    }
  }

  async loadSound(name, path) {
    if (!this.audioContext) return
    
    try {
      const response = await fetch(path)
      const arrayBuffer = await response.arrayBuffer()
      const audioBuffer = await this.audioContext.decodeAudioData(arrayBuffer)
      this.sounds[name] = audioBuffer
    } catch (error) {
      console.warn(`Failed to load sound: ${name}`, error)
    }
  }

  play(name, volume = 1) {
    if (!this.enabled.value || !this.audioContext || !this.sounds[name]) return

    const source = this.audioContext.createBufferSource()
    const gainNode = this.audioContext.createGain()
    
    source.buffer = this.sounds[name]
    gainNode.gain.value = this.masterVolume.value * this.sfxVolume.value * volume
    
    source.connect(gainNode)
    gainNode.connect(this.audioContext.destination)
    
    source.start(0)
  }

  playAttack() {
    this.play('shoot1')
  }

  playHit() {
    this.play('damage1')
  }

  playDamage() {
    this.play('damage2')
  }

  playVictory() {
    this.play('levelComplete')
  }

  playDefeat() {
    this.play('levelFail')
  }

  playCoin() {
    this.play('coin1')
  }

  playPowerup() {
    this.play('powerup1')
  }

  playSwitch() {
    this.play('switch1')
  }

  playMonsterHit() {
    this.play('monsterHit')
  }

  setMasterVolume(value) {
    this.masterVolume.value = Math.min(1, Math.max(0, value))
  }

  setSFXVolume(value) {
    this.sfxVolume.value = Math.min(1, Math.max(0, value))
  }

  setMusicVolume(value) {
    this.musicVolume.value = Math.min(1, Math.max(0, value))
  }

  toggle() {
    this.enabled.value = !this.enabled.value
  }
}

const audioManager = new AudioManager()

export async function initAudio() {
  const soundPaths = {
    shoot1: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Shoot 1.mp3',
    shoot2: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Shoot 2.mp3',
    damage1: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Damage 1.mp3',
    damage2: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Damage 2.mp3',
    coin1: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Coin 1.mp3',
    coin2: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Coin 2.mp3',
    powerup1: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Powerup 1.mp3',
    powerup2: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Powerup 2.mp3',
    levelComplete: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Level Complete 1.mp3',
    levelFail: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Level Fail 1.mp3',
    switch1: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Switch 1.mp3',
    die1: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Die 1.mp3',
    die2: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Die 2.mp3',
    checkpoint: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Checkpoint 1.mp3',
    boxBreak: '/voice/JDSherbert - Pixel Game Essentials SFX Pack - Box Break 1.mp3',
    monsterHit: '/voice/怪物受击.wav'
  }

  for (const [name, path] of Object.entries(soundPaths)) {
    await audioManager.loadSound(name, path)
  }

  return audioManager
}

export { audioManager }
export default audioManager
