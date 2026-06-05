<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">跨境报关平台</div>
      <el-menu :default-active="route.path" router>
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>首页概览</span>
        </el-menu-item>
        <el-menu-item index="/declarations">
          <el-icon><Document /></el-icon>
          <span>报关单管理</span>
        </el-menu-item>
        <el-menu-item index="/purchase-orders">
          <el-icon><ShoppingCart /></el-icon>
          <span>采购单管理</span>
        </el-menu-item>
        <el-menu-item index="/warehouse">
          <el-icon><Box /></el-icon>
          <span>仓储出库</span>
        </el-menu-item>
        <el-menu-item index="/finance">
          <el-icon><Money /></el-icon>
          <span>关税分摊</span>
        </el-menu-item>
        <el-menu-item index="/search">
          <el-icon><Search /></el-icon>
          <span>全局搜索</span>
        </el-menu-item>
        <el-menu-item index="/audit">
          <el-icon><List /></el-icon>
          <span>审计日志</span>
        </el-menu-item>
        <el-sub-menu index="smart">
          <template #title>
            <el-icon><MagicStick /></el-icon>
            <span>智能服务</span>
          </template>
          <el-menu-item index="/hs-review">HS编码归类</el-menu-item>
          <el-menu-item index="/tax-calculator">税率计算</el-menu-item>
          <el-menu-item index="/rcep-rules">RCEP规则</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #304156; }
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
}
</style>
