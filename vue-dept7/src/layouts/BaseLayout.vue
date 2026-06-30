<script setup>
import SiteHeader from "../components/SiteHeader.vue";
import SiteNav from "../components/SiteNav.vue";
import GallerySection from "../components/GallerySection.vue";
import FriendLinks from "../components/FriendLinks.vue";
import PageBottom from "../components/PageBottom.vue";
</script>

<template>
  <div class="layout-container">
    <div class="layout-header">
      <slot name="header">
        <SiteHeader />
        <SiteNav />
      </slot>
    </div>

    <main class="layout-main">
      <RouterView />
    </main>

    <footer class="layout-footer">
      <slot name="footer">
        <GallerySection />
        <FriendLinks />
        <PageBottom />
      </slot>
    </footer>
  </div>
</template>

