<script setup>
import { computed, onMounted, ref, watch } from "vue";
import { RouterLink, useRoute } from "vue-router";
import { fetchNewsList } from "@/api/news.js";

const route = useRoute();

const loading = ref(false);
const errorMessage = ref("");
const newsList = ref([]);
const currentPage = ref(1);
const pageSize = 8;
const total = ref(0);
const abortController = ref(null);

const category = computed(() => String(route.params.category || ""));
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize)));

const formatDate = (value) => {
  if (!value) return "-";
  return value.replace("T", " ").slice(0, 10);
};

const loadNewsList = async () => {
  if (abortController.value) {
    abortController.value.abort();
  }
  abortController.value = new AbortController();
  const signal = abortController.value.signal;

  loading.value = true;
  errorMessage.value = "";

  try {
    const page = await fetchNewsList({
      category: category.value,
      currentPage: currentPage.value,
      pageSize,
      signal,
    });
    if (signal.aborted) return;
    newsList.value = page.records || [];
    total.value = Number(page.total || 0);
  } catch (error) {
    if (error?.name !== "AbortError") {
      errorMessage.value = error?.message || "新闻列表加载失败";
      newsList.value = [];
      total.value = 0;
    }
  } finally {
    if (!signal.aborted) {
      loading.value = false;
    }
  }
};

const changePage = (page) => {
  if (page < 1 || page > totalPages.value || page === currentPage.value) return;
  currentPage.value = page;
  loadNewsList();
};

onMounted(loadNewsList);
watch(category, () => {
  currentPage.value = 1;
  loadNewsList();
});
</script>

<template>
  <section class="list-page">
    <div class="detail-crumb">
      <RouterLink :to="{ name: 'home' }">首页</RouterLink>
      <span>/</span>
      <span>{{ category }}</span>
    </div>

    <div class="list-title-row">
      <h1>{{ category }}</h1>
      <span>共 {{ total }} 条</span>
    </div>

    <p v-if="loading" class="detail-empty">新闻加载中...</p>
    <p v-else-if="errorMessage" class="detail-empty">{{ errorMessage }}</p>

    <ul v-else class="category-news-list">
      <li v-for="item in newsList" :key="item.id">
        <RouterLink :to="{ name: 'articleDetail', params: { id: item.id } }">
          {{ item.title }}
        </RouterLink>
        <span>{{ formatDate(item.publishTime || item.updateTime || item.createTime) }}</span>
      </li>
      <li v-if="!newsList.length" class="category-empty">当前栏目暂无已发布新闻</li>
    </ul>

    <div v-if="totalPages > 1" class="list-pagination">
      <button :disabled="currentPage === 1" @click="changePage(currentPage - 1)">上一页</button>
      <span>{{ currentPage }} / {{ totalPages }}</span>
      <button :disabled="currentPage === totalPages" @click="changePage(currentPage + 1)">下一页</button>
    </div>
  </section>
</template>
