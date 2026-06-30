<script setup>
import { onMounted, ref, watch } from "vue";
import { RouterLink, useRoute } from "vue-router";
import DOMPurify from "dompurify";
import { fetchNewsDetail } from "@/api/news.js";

const route = useRoute();

const news = ref(null);
const loading = ref(false);
const errorMessage = ref("");
const abortController = ref(null);

const formatDateTime = (value) => {
  if (!value) return "-";
  return value.replace("T", " ").slice(0, 16);
};

const getAttachmentUrl = (url) => {
  if (!url) return "#";
  if (/^https?:\/\//i.test(url)) return url;

  const baseUrl = import.meta.env.VITE_API_BASE_URL || "";
  return `${baseUrl}${url.startsWith("/") ? url : `/${url}`}`;
};

const sanitizeHtml = (html) => {
  return DOMPurify.sanitize(html);
};

const loadNews = async () => {
  if (abortController.value) {
    abortController.value.abort();
  }
  abortController.value = new AbortController();

  loading.value = true;
  errorMessage.value = "";
  news.value = null;

  try {
    const result = await fetchNewsDetail(route.params.id, abortController.value.signal);
    if (abortController.value.signal.aborted) return;
    news.value = result;
  } catch (error) {
    if (error?.name !== "AbortError") {
      errorMessage.value = error?.message || "新闻加载失败";
    }
  } finally {
    if (!abortController.value.signal.aborted) {
      loading.value = false;
    }
  }
};

onMounted(loadNews);
watch(() => route.params.id, loadNews);
</script>

<template>
  <article v-if="loading" class="detail-page">
    <div class="detail-crumb">
      <RouterLink :to="{ name: 'home' }">首页</RouterLink>
    </div>
    <p class="detail-empty">新闻加载中...</p>
  </article>

  <article v-else-if="news" class="detail-page">
    <div class="detail-crumb">
      <RouterLink :to="{ name: 'home' }">首页</RouterLink>
      <span>/</span>
      <span>{{ news.category }}</span>
    </div>

    <h1 class="detail-title">{{ news.title }}</h1>
    <div class="detail-meta">
      <span>发布时间：{{ formatDateTime(news.publishTime || news.updateTime || news.createTime) }}</span>
      <span>栏目：{{ news.category }}</span>
      <span v-if="news.supplier">供稿：{{ news.supplier }}</span>
      <span v-if="news.reviewer">审稿：{{ news.reviewer }}</span>
    </div>

    <div class="detail-body" v-html="sanitizeHtml(news.content)"></div>

    <section v-if="news.attachments?.length" class="detail-attachments">
      <h2>附件</h2>
      <a
        v-for="attachment in news.attachments"
        :key="attachment.url || attachment.name"
        :href="getAttachmentUrl(attachment.url)"
        :download="attachment.name"
        target="_blank"
        rel="noopener"
      >
        {{ attachment.name }}
      </a>
    </section>
  </article>

  <article v-else class="detail-page">
    <div class="detail-crumb">
      <RouterLink :to="{ name: 'home' }">首页</RouterLink>
    </div>
    <h1 class="detail-title">未找到新闻</h1>
    <p class="detail-empty">{{ errorMessage || `当前新闻 ${route.params.id} 暂无可发布内容。` }}</p>
  </article>
</template>
