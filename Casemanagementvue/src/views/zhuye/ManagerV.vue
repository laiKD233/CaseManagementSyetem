<template>
  <div>
    <el-container>
      <el-header style="background-color: #87CEFA; height: 60px; color: #333; line-height: 60px;">
        <span style="font-size: 40px; font-weight: bold; margin-left: 10px;">病历管理系统</span>
        <div style="float: right;">
          <span style="font-size: 20px; margin-right: 15px;">欢迎您，管理员</span>
          <el-button type="primary" icon="el-icon-switch-button" @click="logout" style="background-color: #1E90FF; border-color: #1E90FF;">退出登录</el-button>
        </div>
      </el-header>

      <el-container style="height:700px;">
        <el-aside width="200px">
          <el-menu background-color="#f0f2f5" active-text-color="#1E90FF" :default-active="activeIndex">
            <el-menu-item index="1" @click="changeContent('userManage')">
              <i class="el-icon-user"></i>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="2" @click="changeContent('recordManage')">
              <i class="el-icon-document"></i>
              <span>病历管理</span>
            </el-menu-item>
            <el-menu-item index="3" @click="changeContent('dataStatistics')">
              <i class="el-icon-document"></i>
              <span>数据统计</span>
            </el-menu-item>
            <el-menu-item index="4" @click="changeContent('systemSettings')">
              <i class="el-icon-setting"></i>
              <span>系统设置</span>
            </el-menu-item>
            <el-menu-item index="5" @click="changeContent('personalCenter')">
              <i class="el-icon-user-solid"></i>
              <span>个人中心</span>
            </el-menu-item>
          </el-menu>
        </el-aside>

        <el-main style="background-color: #f6f8fa; padding: 20px;">

          <!-- 用户管理内容 -->
          <div v-if="currentContent === 'userManage'">
            <div class="page-header"> <!--意思是：表格头部-->
              <h2>用户管理</h2>
              <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAddUser">新增医生</el-button>
            </div>
            <el-card class="box-card">
              <div slot="header" class="clearfix"> 
                <span>医生列表</span>
                <el-input 
                  placeholder="请输入姓名或职位搜索" 
                  v-model="userSearchText" 
                  style="width: 250px; float: right"
                  prefix-icon="el-icon-search">
                </el-input>
              </div>
              <div v-if="error" class="error-message">
                <el-alert
                  title="获取数据失败"
                  type="error"
                  :description="error"
                  show-icon>
                </el-alert>
              </div>
              <el-table :data="users" style="width: 100%" border v-loading="loading">
                <el-table-column prop="id" label="ID" width="80"></el-table-column>
                <el-table-column prop="username" label="用户名" width="120"></el-table-column>
                <el-table-column prop="name" label="姓名" width="120"></el-table-column>
                <el-table-column prop="role" label="职位"></el-table-column>
                <el-table-column prop="departmentId" label="科室">  <!--prop是属性，label是标签-->
                  <template slot-scope="scope"> <!--template是模板，slot-scope是作用域，scope是作用域的变量-->
                    <span>
                      {{
                        scope.row.departmentId == 1 ? '内科' :
                        scope.row.departmentId == 2 ? '外科' :
                        scope.row.departmentId == 3 ? '妇科' :
                        scope.row.departmentId == 4 ? '儿科' :
                        scope.row.departmentId == 5 ? '骨科' : 
                        scope.row.departmentId ? '其他科室' : '未分配'
                      }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="phone" label="联系方式"></el-table-column>
                <el-table-column prop="email" label="邮箱"></el-table-column>
                <el-table-column prop="specialty" label="专业特长"></el-table-column>
                <el-table-column prop="bio" label="简介" width="180"></el-table-column>
                <el-table-column label="操作" width="150">
                  <template slot-scope="scope">
                    <el-button size="mini" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
                    <el-button size="mini" type="danger" @click="handleDeleteUser(scope.row)">禁用</el-button>
                  </template>
                </el-table-column>
              </el-table>
              <div class="pagination-container">
                <el-pagination
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                  :current-page="currentPage"
                  :page-sizes="[10, 20, 30, 50]"
                  :page-size="pageSize"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="users.length">
                </el-pagination>
              </div>
            </el-card>
          </div>


          <!-- 病历管理内容 -->
          <div v-if="currentContent === 'recordManage'"><!--currentContent是当前选中的内容-->
            <div class="page-header">
              <h2>病历管理</h2>
              <el-button type="primary" size="small" icon="el-icon-plus">新增病历</el-button>
            </div>
            
            <el-card class="box-card">
              <div slot="header" class="clearfix">
                <span>病历列表</span>
                <el-input 
                  placeholder="请输入病历编号或患者姓名" 
                  v-model="searchText" 
                  style="width: 250px; float: right"
                  prefix-icon="el-icon-search">
                </el-input>
              </div>
              
              <el-table :data="patientRecords" stripe style="width: 100%" border>
                <el-table-column prop="recordId" label="病历编号" width="100"></el-table-column>
                <el-table-column prop="patientName" label="患者姓名" width="120"></el-table-column>
                <el-table-column prop="patientGender" label="性别" width="60"></el-table-column>
                <el-table-column prop="patientAge" label="年龄" width="60"></el-table-column>
                <el-table-column prop="department" label="看病科室"></el-table-column>
                <el-table-column prop="doctor" label="主治医师"></el-table-column>
                <el-table-column prop="diagnosis" label="诊断"></el-table-column>
                <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
                <el-table-column label="操作" width="200">
                  <template slot-scope="scope">
                    <el-button size="mini" type="primary" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
                    <el-button size="mini" type="danger" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
              
              <div class="pagination-container">
                <el-pagination
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                  :current-page="currentPage"
                  :page-sizes="[10, 20, 30, 50]"
                  :page-size="pageSize"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="total">
                </el-pagination>
              </div>
            </el-card>
          </div>
          
          

          <div v-if="currentContent !== 'recordManage' && currentContent !== 'userManage'">
            <el-card class="box-card">
              <div slot="header" class="clearfix">
                <span>{{ contentTitles[currentContent] }}</span>
              </div>
              <div style="padding: 20px;">
                <!-- 数据统计内容 -->
                <div v-if="currentContent === 'dataStatistics'">
                  <div class="chart-container">
                    <div class="chart-item">
                      <h3>门诊量统计</h3>
                      <div ref="visitChart" style="width: 100%; height: 300px;"></div>
                    </div>
                    <div class="chart-item">
                      <h3>科室分布</h3>
                      <div ref="departmentChart" style="width: 100%; height: 300px;"></div>
                    </div>
                  </div>
                  <div class="chart-container">
                    <div class="chart-item">
                      <h3>病种比例</h3>
                      <div ref="diseaseChart" style="width: 100%; height: 300px;"></div>
                    </div>
                    <div class="chart-item">
                      <h3>患者年龄分布</h3>
                      <div ref="ageChart" style="width: 100%; height: 300px;"></div>
                    </div>
                  </div>
                </div>
                
                <!-- 系统设置内容 -->
                <div v-if="currentContent === 'systemSettings'">
                  <el-tabs v-model="activeTab">
                    <el-tab-pane label="基本设置" name="basic">
                      <el-form :model="systemSettings" label-width="120px">
                        <el-form-item label="系统名称">
                          <el-input v-model="systemSettings.systemName"></el-input>
                        </el-form-item>
                        <el-form-item label="系统Logo">
                          <el-upload
                            action="#"
                            list-type="picture-card"
                            :auto-upload="false">
                            <i slot="default" class="el-icon-plus"></i>
                          </el-upload>
                        </el-form-item>
                        <el-form-item label="系统公告">
                          <el-input type="textarea" v-model="systemSettings.announcement" rows="4"></el-input>
                        </el-form-item>
                      </el-form>
                    </el-tab-pane>
                    <el-tab-pane label="权限设置" name="permission">
                      <el-table :data="rolePermissions" border style="width: 100%">
                        <el-table-column prop="roleName" label="角色名称" width="180"></el-table-column>
                        <el-table-column label="用户管理">
                          <template slot-scope="scope">
                            <el-switch v-model="scope.row.permissions.userManage"></el-switch>
                          </template>
                        </el-table-column>
                        <el-table-column label="病历管理">
                          <template slot-scope="scope">
                            <el-switch v-model="scope.row.permissions.recordManage"></el-switch>
                          </template>
                        </el-table-column>
                        <el-table-column label="数据统计">
                          <template slot-scope="scope">
                            <el-switch v-model="scope.row.permissions.dataStatistics"></el-switch>
                          </template>
                        </el-table-column>
                        <el-table-column label="系统设置">
                          <template slot-scope="scope">
                            <el-switch v-model="scope.row.permissions.systemSettings"></el-switch>
                          </template>
                        </el-table-column>
                      </el-table>
                    </el-tab-pane>
                    <el-tab-pane label="科室管理" name="department">
                      <div style="margin-bottom: 20px;">
                        <el-button type="primary" size="small" icon="el-icon-plus">新增科室</el-button>
                      </div>
                      <el-table :data="departments" border style="width: 100%">
                        <el-table-column prop="id" label="编号" width="100"></el-table-column>
                        <el-table-column prop="name" label="科室名称" width="180"></el-table-column>
                        <el-table-column prop="description" label="科室描述"></el-table-column>
                        <el-table-column prop="status" label="状态" width="100">
                          <template slot-scope="scope">
                            <el-tag :type="scope.row.status ? 'success' : 'danger'">
                              {{ scope.row.status ? '启用' : '禁用' }}
                            </el-tag>
                          </template>
                        </el-table-column>
                        <el-table-column label="操作" width="200">
                          <template slot-scope="scope">
                            <el-button size="mini" type="primary" icon="el-icon-edit">编辑</el-button>
                            <el-button size="mini" type="danger" icon="el-icon-delete">删除</el-button>
                          </template>
                        </el-table-column>
                      </el-table>
                    </el-tab-pane>
                  </el-tabs>
                  <div style="margin-top: 20px; text-align: center;">
                    <el-button type="primary" @click="saveSystemSettings">保存设置</el-button>
                    <el-button @click="resetSystemSettings">重置</el-button>
                  </div>
                </div>
                
                <!-- 个人中心内容 -->
                <div v-if="currentContent === 'personalCenter'">
                  <el-row :gutter="20">
                    <el-col :span="8">
                      <el-card shadow="always">
                        <div style="text-align: center; padding: 20px;">
                          <el-avatar :size="100" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"></el-avatar>
                          <h2 style="margin-top: 10px;">{{ adminInfo.name }}</h2>
                          <p>{{ adminInfo.role }}</p>
                          <el-button type="primary" plain icon="el-icon-camera" size="small">更换头像</el-button>
                        </div>
                        <el-divider></el-divider>
                        <div class="info-item">
                          <span>上次登录时间</span>
                          <span>{{ adminInfo.lastLogin }}</span>
                        </div>
                        <div class="info-item">
                          <span>账号创建时间</span>
                          <span>{{ adminInfo.createTime }}</span>
                        </div>
                      </el-card>
                    </el-col>
                    <el-col :span="16">
                      <el-card shadow="always">
                        <div slot="header" class="clearfix">
                          <span>基本信息</span>
                          <el-button style="float: right; padding: 3px 0" type="text" @click="editMode = !editMode">
                            {{ editMode ? '取消编辑' : '编辑资料' }}
                          </el-button>
                        </div>
                        <el-form :model="adminInfo" label-width="100px" :disabled="!editMode">
                          <el-form-item label="姓名">
                            <el-input v-model="adminInfo.name"></el-input>
                          </el-form-item>
                          <el-form-item label="手机号">
                            <el-input v-model="adminInfo.phone"></el-input>
                          </el-form-item>
                          <el-form-item label="邮箱">
                            <el-input v-model="adminInfo.email"></el-input>
                          </el-form-item>
                          <el-form-item label="职位">
                            <el-input v-model="adminInfo.position"></el-input>
                          </el-form-item>
                          <el-form-item label="个人简介">
                            <el-input type="textarea" v-model="adminInfo.bio" rows="4"></el-input>
                          </el-form-item>
                          <el-form-item v-if="editMode">
                            <el-button type="primary" @click="saveAdminInfo">保存</el-button>
                            <el-button @click="resetAdminInfo">重置</el-button>
                          </el-form-item>
                        </el-form>
                      </el-card>
                      <el-card shadow="always" style="margin-top: 20px;">
                        <div slot="header" class="clearfix">
                          <span>修改密码</span>
                        </div>
                        <el-form :model="passwordForm" label-width="100px">
                          <el-form-item label="原密码">
                            <el-input type="password" v-model="passwordForm.oldPassword" show-password></el-input>
                          </el-form-item>
                          <el-form-item label="新密码">
                            <el-input type="password" v-model="passwordForm.newPassword" show-password></el-input>
                          </el-form-item>
                          <el-form-item label="确认密码">
                            <el-input type="password" v-model="passwordForm.confirmPassword" show-password></el-input>
                          </el-form-item>
                          <el-form-item>
                            <el-button type="primary" @click="changePassword">修改密码</el-button>
                            <el-button @click="resetPasswordForm">重置</el-button>
                          </el-form-item>
                        </el-form>
                      </el-card>
                    </el-col>
                  </el-row>
                </div>
                
                <!-- 如果是其他未实现的功能，保留原来的空状态 -->
                <el-empty v-if="currentContent !== 'dataStatistics' && currentContent !== 'systemSettings' && currentContent !== 'personalCenter'" description="功能开发中，敬请期待"></el-empty>
              </div>
            </el-card>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
  import axios from 'axios';
  export default {
  data() {
    return {
      activeIndex: "1", // 默认选中的是用户管理（索引是1）
      currentContent: "userManage",//默认选中的内容（用户管理）
      searchText: "",//搜索框的内容
      userSearchText: "",//用户搜索框内容
      currentPage: 1,//当前页
      pageSize: 10,//每页显示的条数
      total: 0,//总条数
      contentTitles: {
        userManage: "用户管理",
        recordManage: "病历管理",
        dataStatistics: "数据统计",
        systemSettings: "系统设置",
        personalCenter: "个人中心"
      },
      patientRecords: [
        {
          recordId: "BL20240001",
          patientName: "张三",
          patientGender: "男",
          patientAge: 45,
          department: "内科",
          doctor: "李医生",
          diagnosis: "高血压",
          createTime: "2024-04-01 09:30:22"
        },
        {
          recordId: "BL20240002",
          patientName: "李四",
          patientGender: "女",
          patientAge: 32,
          department: "妇科",
          doctor: "王医生",
          diagnosis: "妇科炎症",
          createTime: "2024-04-01 11:05:18"
        },
        {
          recordId: "BL20240003",
          patientName: "王五",
          patientGender: "男",
          patientAge: 28,
          department: "骨科",
          doctor: "赵医生",
          diagnosis: "腰椎间盘突出",
          createTime: "2024-04-02 14:22:36"
        }
      ],
       // 用户管理相关数据
       users: [],//用户数据，默认是空数组
       loading: false,//加载状态，默认是false，表示没有加载
       error: null,//错误信息，默认是null，表示没有错误
      // 数据统计相关数据
      chartData: {
        visits: {
          months: ['1月', '2月', '3月', '4月', '5月', '6月'],
          data: [120, 132, 101, 134, 90, 180]
        }
      },
      
      // 系统设置相关数据
      activeTab: 'basic',
      systemSettings: {
        systemName: '病历管理系统',
        logo: '',
        announcement: '欢迎使用病历管理系统，系统目前处于测试阶段，如有问题请联系管理员。'
      },
      rolePermissions: [
        {
          roleName: '系统管理员',
          permissions: {
            userManage: true,
            recordManage: true,
            dataStatistics: true,
            systemSettings: true
          }
        },
        {
          roleName: '医生',
          permissions: {
            userManage: false,
            recordManage: true,
            dataStatistics: true,
            systemSettings: false
          }
        },
        {
          roleName: '护士',
          permissions: {
            userManage: false,
            recordManage: true,
            dataStatistics: false,
            systemSettings: false
          }
        }
      ],
      departments: [
        { id: 1, name: '内科', description: '处理内部器官疾病', status: true },
        { id: 2, name: '外科', description: '处理需要手术的疾病', status: true },
        { id: 3, name: '妇科', description: '处理女性生殖系统疾病', status: true },
        { id: 4, name: '儿科', description: '处理儿童疾病', status: true },
        { id: 5, name: '骨科', description: '处理骨骼和肌肉系统疾病', status: true }
      ],
      
      // 个人中心相关数据
      editMode: false,
      adminInfo: {
        name: '系统管理员',
        role: '超级管理员',
        phone: '13800138000',
        email: 'admin@hospital.com',
        position: '系统管理员',
        bio: '负责医院系统的全面管理和维护',
        lastLogin: '2024-04-10 08:30:22',
        createTime: '2023-01-01 00:00:00'
      },
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    };
  },
  methods: {
    getUsers() {
       this.loading = true;//加载状态
       this.error = null;//错误信息
       axios.get('http://localhost:9090/user/findAll')
         .then(result => {
           this.users = result.data;
           this.loading = false;
         })
         .catch(err => {
           console.error('获取用户数据失败:', err);
           this.error = err.message || '获取数据时发生错误';
           this.loading = false;
         });
    },
    logout() {
      this.$router.push('/login');
    },
    changeContent(content) {
      this.currentContent = content;
      
      // 如果是数据统计页面，在下一个渲染周期初始化图表
      if (content === 'dataStatistics') {
        this.$nextTick(() => {
          this.initCharts();
        });
      }
    },
    handleEdit(row) {
      console.log('编辑', row);
      this.$message({
        message: '编辑功能开发中',
        type: 'info'
      });
    },
    handleAddUser() {
      this.$message({
        message: '新增医生功能开发中',
        type: 'info'
      });
    },
    handleDeleteUser(row) {
      this.$confirm(`确定要禁用 ${row.realName} 医生的账号吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message({
          type: 'success',
          message: '禁用成功!'
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消操作'
        });          
      });
    },
    handleSizeChange(val) {
      this.pageSize = val;
      console.log(`每页 ${val} 条`);
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      console.log(`当前页: ${val}`);
    },
    
    // 数据统计相关方法
    initCharts() {
      // 假设我们使用了echarts库，这里模拟初始化图表
      console.log('初始化图表数据');
      this.$message({
        message: '图表数据加载成功',
        type: 'success'
      });
    },
    
    // 系统设置相关方法
    saveSystemSettings() {
      this.$message({
        message: '系统设置保存成功',
        type: 'success'
      });
    },
    resetSystemSettings() {
      this.systemSettings = {
        systemName: '病历管理系统',
        logo: '',
        announcement: '欢迎使用病历管理系统，系统目前处于测试阶段，如有问题请联系管理员。'
      };
      this.$message({
        message: '系统设置已重置',
        type: 'info'
      });
    },
    
    // 个人中心相关方法
    saveAdminInfo() {
      this.editMode = false;
      this.$message({
        message: '个人信息保存成功',
        type: 'success'
      });
    },
    resetAdminInfo() {
      // 重置个人信息
      this.adminInfo = {
        name: '系统管理员',
        role: '超级管理员',
        phone: '13800138000',
        email: 'admin@hospital.com',
        position: '系统管理员',
        bio: '负责医院系统的全面管理和维护',
        lastLogin: '2024-04-10 08:30:22',
        createTime: '2023-01-01 00:00:00'
      };
      this.$message({
        message: '个人信息已重置',
        type: 'info'
      });
    },
    changePassword() {
      if (!this.passwordForm.oldPassword || !this.passwordForm.newPassword || !this.passwordForm.confirmPassword) {
        this.$message({
          message: '请填写完整的密码信息',
          type: 'warning'
        });
        return;
      }
      
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        this.$message({
          message: '两次输入的新密码不一致',
          type: 'error'
        });
        return;
      }
      
      this.$message({
        message: '密码修改成功',
        type: 'success'
      });
      this.resetPasswordForm();
    },
    resetPasswordForm() {
      this.passwordForm = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
    },
    handleDelete(row) {
      this.$confirm(`确定要删除患者 ${row.patientName} 的病历记录吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message({
          type: 'success',
          message: '删除成功!'
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });          
      });
    }
  },
  created() {//创建时执行函数
    // 计算总数据量
    this.total = this.patientRecords.length;
    // 获取用户数据
    this.getUsers();
  }
};
</script>

<style>
.el-header {
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.12);
  z-index: 999;
}

.el-menu-item {
  font-size: 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #333;
}

.box-card {
  margin-bottom: 20px;
}

.error-message {
  margin-bottom: 15px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

/* 数据统计样式 */
.chart-container {
  display: flex;
  margin-bottom: 20px;
}

.chart-item {
  flex: 1;
  background-color: #fff;
  border-radius: 4px;
  padding: 15px;
  margin: 0 10px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.chart-item:first-child {
  margin-left: 0;
}

.chart-item:last-child {
  margin-right: 0;
}

.chart-item h3 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #333;
  font-size: 16px;
}

/* 个人中心样式 */
.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  padding: 5px 20px;
}

.info-item span:first-child {
  color: #909399;
}

.info-item span:last-child {
  color: #606266;
  font-weight: bold;
}

.el-form-item {
  margin-bottom: 22px;
}
</style>
