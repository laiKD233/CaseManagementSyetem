<template>
  <div class="login-container">
    <div class="login-box">
      <h1>病历管理系统</h1>
      <div class="login-form">
        <el-input
          v-model="loginForm.username"
          placeholder="请输入用户名"
          prefix-icon="el-icon-user"
          clearable
        ></el-input>
        <el-input
          v-model="loginForm.password"
          placeholder="请输入密码"
          prefix-icon="el-icon-lock"
          show-password
          clearable
        ></el-input>
        <div class="user-type">
          <span>选择用户类型：</span>
          <el-radio-group v-model="loginForm.userType">
            <el-radio label="doctor">医生</el-radio>
            <el-radio label="admin">管理员</el-radio>
          </el-radio-group>
        </div>
        <div class="login-buttons">
          <el-button type="primary" @click="handleLogin" style="width: 100%">登录</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LoginV',
  data() {
    return {
      loginForm: {
        username: '',
        password: '',
        userType: 'doctor'
      }
    };
  },
  methods: {
    handleLogin() {
      if (!this.loginForm.username || !this.loginForm.password) {
        this.$message.error('请输入正确的用户名和密码');
        return;
      }
      
      // 模拟登录成功
      this.$message.success('登录成功');
      
      // 根据用户类型跳转到不同页面
      if (this.loginForm.userType === 'admin') {
        this.$router.push('/manager');
      } else if (this.loginForm.userType === 'doctor') {
        this.$router.push('/doctor');
      }
    }
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  width: 100vw;
  background: linear-gradient(rgba(255, 255, 255, 0.7), rgba(255, 255, 255, 0.7)), url('https://img.freepik.com/free-vector/hospital-corridor-empty-interior-with-seats_107791-10678.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
  overflow: hidden;
}

.login-container::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 182, 193, 0.3); /* 柔和的粉红色 */
  z-index: -1;
}

.login-box {
  width: 450px;
  background-color: rgba(255, 255, 255, 0.9);
  border-radius: 10px;
  padding: 40px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
  text-align: center;
  z-index: 1;
}

h1 {
  font-size: 28px;
  color: #333;
  margin-bottom: 30px;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.account-number {
  text-align: center;
  color: #666;
  font-size: 14px;
  margin-bottom: 10px;
}

.el-input {
  margin-bottom: 5px;
}

.user-type {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 10px 0;
}

.user-type span {
  margin-right: 10px;
  color: #666;
}

.login-buttons {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.login-buttons .el-button {
  width: 45%;
}
</style>
