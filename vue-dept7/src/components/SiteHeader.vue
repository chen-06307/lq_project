<script setup>
import { ref } from "vue";
import logoImage from "@/photoes/logo.png";

const searchQuery = ref("");

const handleSchoolHome = () => {
  window.open("https://www.guet.edu.cn/", "_blank");
};

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    // TODO: 接入实际搜索功能
    console.log("搜索:", searchQuery.value);
  }
};
</script>

<template>
  <header class="site-header">
    <div class="header-shell">
      <div class="logo-placeholder">
        <img :src="logoImage" alt="学院Logo" class="logo-image" />
      </div>
      <div class="header-tools">
        <div class="header-actions">
          <button type="button" class="text-action">加入收藏</button>
          <span class="action-divider">|</span>
          <button type="button" class="text-action" @click="handleSchoolHome">
            学校主页
          </button>
        </div>
        <form class="search-box" role="search" @submit.prevent="handleSearch">
          <input
            v-model="searchQuery"
            type="search"
            class="search-input"
            placeholder="请输入关键字搜索"
          />
          <button type="submit" class="search-button" aria-label="搜索">
            <svg viewBox="0 0 24 24" class="search-icon" aria-hidden="true">
              <circle cx="11" cy="11" r="7.5" />
              <line x1="16.7" y1="16.7" x2="21" y2="21" />
            </svg>
          </button>
        </form>
      </div>
    </div>
  </header>
</template>
