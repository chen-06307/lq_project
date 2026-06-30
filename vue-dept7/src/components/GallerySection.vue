<script setup>
import photo1 from "@/photoes/001.png";
import photo2 from "@/photoes/002.png";
import photo3 from "@/photoes/003.png";
import photo4 from "@/photoes/004.png";
import photo5 from "@/photoes/005.png";
import photo6 from "@/photoes/006.png";
import photo7 from "@/photoes/007.png";

const gallery = [
  { img: photo1, title: "第十四届学生会照片", url: "https://www.guet.edu.cn/dept7/2022/0323/c1143a15622/page.htm" },
  { img: photo2, title: "我院教师在大学数学课程教学创新比赛中获奖", url: "https://www.guet.edu.cn/dept7/2022/0317/c1143a15611/page.htm" },
  { img: photo3, title: "袁亚湘院士指导学科建设", url: "https://www.guet.edu.cn/dept7/2022/0317/c1143a15602/page.htm" },
  { img: photo4, title: "2021年学院党员学习活动", url: "https://www.guet.edu.cn/dept7/2022/0317/c1143a15596/page.htm" },
  { img: photo5, title: "2021校运动会合影", url: "https://www.guet.edu.cn/dept7/2022/0317/c1143a15591/page.htm" },
  { img: photo6, title: "数学与计算科学学院实验室概况", url: "https://www.guet.edu.cn/dept7/2022/0317/c1143a15584/page.htm" },
  { img: photo7, title: "The 5th International Conference on Matrix Inequalities and Matrix Equations", url: "https://www.guet.edu.cn/dept7/2022/0317/c1143a15580/page.htm" },
];
</script>

<template>
  <footer class="site-footer">
    <div class="box-header">
      <span class="box-title">学院风采</span>
      <a href="https://www.guet.edu.cn/dept7/1143/list.htm" class="box-more">more</a>
    </div>
    <div class="footer-body">
      <a v-for="item in gallery" :key="item.url" :href="item.url" class="gallery-item">
        <img :src="item.img" alt="" class="gallery-img" />
        <div class="gallery-title">{{ item.title }}</div>
      </a>
    </div>
  </footer>
</template>
