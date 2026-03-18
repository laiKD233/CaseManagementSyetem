import Vue from "vue";
import VueRouter from "vue-router";
import DoctorV from "../views/zhuye/DoctorV.vue";
import ManagerV from "../views/zhuye/ManagerV.vue"; 
import LoginV from "../views/login/LoginV.vue";
Vue.use(VueRouter);

const routes = [
  {
    path: "/manager",
    name: "manager",
    component: () =>import("../views/zhuye/ManagerV.vue"),
  },
  {
    path: "/doctor",
    name: "doctor",
    component: () =>import("../views/zhuye/DoctorV.vue"),
  },
  {
    path: "/login",
    name: "login",
    component: () =>import("../views/login/LoginV.vue"),
  },
  {
    path: "/",
    redirect: "/login",
  },
];

const router = new VueRouter({
  routes,
});

export default router;
