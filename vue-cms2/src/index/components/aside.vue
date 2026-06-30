<script setup lang="ts">
import {computed, ref, watch} from "vue";
import {useRoute} from "vue-router";
import {useUserStore} from "@/stores/user.ts";

interface MenuItem {
  id: number;
  name: string;
  menuType?: string;
  path?: string;
  parentId?: number;
  sort?: number;
  children?: MenuItem[];
}

const userStore = useUserStore();
const route = useRoute();

const isVisibleMenu = (menu: MenuItem) => (menu.menuType || '').toUpperCase() !== 'BUTTON'

const normalizeMenuTree = (menus: MenuItem[] = []): MenuItem[] => {
  return menus
      .filter(isVisibleMenu)
      .map((menu) => ({
        ...menu,
        children: normalizeMenuTree(menu.children || [])
      }))
      .filter((menu) => Boolean(menu.path) || Boolean(menu.children?.length))
}

const menuData = computed<MenuItem[]>(() => normalizeMenuTree(userStore.userInfo?.menuTree || []))

const activeIndex = ref<number>(0);

const containsCurrentRoute = (menu: MenuItem): boolean => {
  if (menu.path === route.path) {
    return true
  }

  return Boolean(menu.children?.some(containsCurrentRoute))
}

const syncActiveIndex = () => {
  activeIndex.value = menuData.value.findIndex(containsCurrentRoute)
}

watch(() => route.path, syncActiveIndex, {immediate: true})
watch(menuData, syncActiveIndex)

const toggleMenu = (idx: number) => {
  activeIndex.value = activeIndex.value === idx ? -1 : idx
}
</script>

<template>
  <div class="aside">
    <ul class="menu">
      <li v-for="(menu,idx) in menuData" :key="menu.id">
        <div class="menu-title" v-bind:class="{active: activeIndex==idx}" @click="menu.children?.length ? toggleMenu(idx) : undefined">
          <div class="left">
            <div class="icon"></div>
            <router-link v-if="!menu.children?.length && menu.path" :to="menu.path" @click.stop>{{ menu.name }}</router-link>
            <span v-else>{{ menu.name }}</span>
          </div>
          <i v-if="menu.children?.length" class="arrow"></i>
        </div>
        <ul v-if="menu.children?.length" class="submenu" :class="{show: activeIndex==idx}">
          <li v-for="secondMenu in menu.children" :key="secondMenu.id">
            <router-link v-if="secondMenu.path" :to="secondMenu.path">{{ secondMenu.name }}</router-link>
            <span v-else>{{ secondMenu.name }}</span>
          </li>
        </ul>
      </li>
    </ul>
  </div>
</template>

<style scoped>
.aside {
  width: 260px;
  min-width: 260px;
  flex: 0 0 260px;
  background: #fff;
  border-right: 1px solid #e5e6eb;
  height: 100%;
  overflow-y: auto;
}

li a {
  text-decoration: none;
  color: #999999;
}

.menu {
  list-style: none;
  padding: 0;
  margin: 0;
}

.menu > li {
  border-bottom: 1px solid #eee;
}

.menu-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  cursor: pointer;
  color: #333;
}

.menu-title.active {
  color: #1677ff;
}

.menu-title .left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
  white-space: nowrap;
}

.menu-title .left a,
.menu-title .left span,
.submenu a,
.submenu span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.icon {
  width: 18px;
  height: 18px;
  background: #1677ff;
  border-radius: 3px;
  opacity: 0.85;
}

.menu-title:not(.active) .icon {
  background: #999;
  opacity: 0.6;
}

.arrow {
  border: solid #666;
  border-width: 0 2px 2px 0;
  display: inline-block;
  padding: 4px;
  transform: rotate(45deg);
  transition: transform 0.2s;
}

.menu-title.active .arrow {
  transform: rotate(-135deg);
  border-color: #1677ff;
}

.submenu {
  list-style: none;
  padding-left: 32px;
  margin: 0;
  display: none;
  position: relative;
}

.submenu::before {
  content: "";
  position: absolute;
  left: 18px;
  top: 0;
  bottom: 0;
  border-left: 1px dotted #c0c4cc;
}

.submenu li {
  padding: 10px 0 10px 20px;
  color: #666;
  position: relative;
  cursor: pointer;
}

.submenu li::before {
  content: "";
  position: absolute;
  left: -2px;
  top: 50%;
  width: 12px;
  border-top: 1px dotted #c0c4cc;
}

.submenu li:hover {
  color: #1677ff;
}

.submenu.show {
  display: block;
}
</style>
