<template>
  <div id="app">
    <router-view></router-view><!-- 路由视图 -->
  </div>
</template>

<script>
import DoctorV from './views/zhuye/DoctorV.vue';
import ManagerV from './views/zhuye/ManagerV.vue';
import LoginV from './views/login/LoginV.vue';

export default {
  components: {
    DoctorV,
    ManagerV,
    LoginV,
  },
  data() {
    return {};
  },
};
</script>

<style></style>
