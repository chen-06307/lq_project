<script setup>
import { ref, onMounted, onUnmounted } from "vue";
import slide1 from "@/photoes/1.png";
import slide2 from "@/photoes/2.png";
import slide3 from "@/photoes/3.png";
import slide4 from "@/photoes/4.png";
import slide5 from "@/photoes/5.png";
import slide6 from "@/photoes/6.png";

const slides = [slide1, slide2, slide3, slide4, slide5, slide6];
const current = ref(0);
const timer = ref(null);

const AUTO_PLAY_INTERVAL = 3000;

const startTimer = () => {
  stopTimer();
  timer.value = setInterval(() => {
    current.value = (current.value + 1) % slides.length;
  }, AUTO_PLAY_INTERVAL);
};

const stopTimer = () => {
  if (timer.value) {
    clearInterval(timer.value);
    timer.value = null;
  }
};

const goTo = (index) => {
  current.value = index;
  startTimer();
};

onMounted(() => {
  startTimer();
});

onUnmounted(() => {
  stopTimer();
});
</script>

<template>
  <article class="showcase-box">
    <img :src="slides[current]" alt="" class="showcase-img" />
    <div class="showcase-dots">
      <span
        v-for="(slide, i) in slides"
        :key="slide"
        class="dot"
        :class="{ active: i === current }"
        @click="goTo(i)"
      ></span>
    </div>
  </article>
</template>
