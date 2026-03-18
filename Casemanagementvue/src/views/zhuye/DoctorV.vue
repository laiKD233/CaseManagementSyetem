<template>
    <div>
      <el-container>
        <el-header style="background-color: #87CEFA; height: 60px; color: #333; line-height: 60px;">
          <span style="font-size: 40px; font-weight: bold; margin-left: 10px;">病历管理系统</span>
          <div style="float: right;">
            <span style="font-size: 20px; margin-right: 15px;">欢迎您，医生</span>
            <el-button type="primary" icon="el-icon-switch-button" @click="logout" style="background-color: #1E90FF; border-color: #1E90FF;">退出登录</el-button>
          </div>
        </el-header>
        <el-container style="height:700px;">
          <el-aside width="200px">
            <el-menu background-color="#f0f2f5" active-text-color="#1E90FF" :default-active="activeIndex">
              <el-menu-item index="1" @click="changeContent('recordManage')">
                <i class="el-icon-document"></i>
                <span>病历管理</span>
              </el-menu-item>
              <el-menu-item index="2" @click="changeContent('workRemind')">
                <i class="el-icon-user"></i>
                <span>工作提醒</span>
              </el-menu-item>
              <el-menu-item index="3" @click="changeContent('reportGenerate')">
                <i class="el-icon-s-custom"></i>
                <span>报告生成</span>
              </el-menu-item>
              <el-menu-item index="4" @click="changeContent('personalCenter')">
                <i class="el-icon-data-analysis"></i>
                <span>个人中心</span>
              </el-menu-item>
            </el-menu>
          </el-aside>
          <el-main style="background-color: #f6f8fa; padding: 20px;">
            <!-- 病历管理内容 -->
            <div v-if="currentContent === 'recordManage'">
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

            
            <div v-if="currentContent !== 'recordManage'">
                <el-card class="box-card">
                <div slot="header" class="clearfix">
                    <span>{{ contentTitles[currentContent] }}</span>
                </div>
                <div style="padding: 20px;">
                    <!-- 工作提醒内容 -->
                    <div v-if="currentContent === 'workRemind'">
                      <el-tabs v-model="workActiveTab">
                        <el-tab-pane label="待处理病例" name="pendingCases">
                          <div class="remind-header">
                            <span>共有 {{ pendingCases.length }} 个待处理病例</span>
                            <el-select v-model="pendingFilter" placeholder="请选择" size="small" style="width: 120px;">
                              <el-option label="全部" value="all"></el-option>
                              <el-option label="紧急" value="urgent"></el-option>
                              <el-option label="一般" value="normal"></el-option>
                            </el-select>
                          </div>
                          
                          <el-table :data="pendingCases" style="width: 100%" border>
                            <el-table-column prop="patientName" label="患者姓名" width="120"></el-table-column>
                            <el-table-column prop="patientInfo" label="患者信息" width="180"></el-table-column>
                            <el-table-column prop="visitTime" label="就诊时间" width="180"></el-table-column>
                            <el-table-column prop="description" label="病情描述"></el-table-column>
                            <el-table-column prop="priority" label="优先级" width="100">
                              <template slot-scope="scope">
                                <el-tag :type="scope.row.priority === '紧急' ? 'danger' : 'info'">
                                  {{ scope.row.priority }}
                                </el-tag>
                              </template>
                            </el-table-column>
                            <el-table-column label="操作" width="200">
                              <template slot-scope="scope">
                                <el-button size="mini" type="primary" @click="handleCase(scope.row)">处理</el-button>
                              </template>
                            </el-table-column>
                          </el-table>
                        </el-tab-pane>
                        
                        <el-tab-pane label="待填写报告" name="pendingReports">
                          <div class="remind-header">
                            <span>共有 {{ pendingReports.length }} 个待填写报告</span>
                            <el-date-picker
                              v-model="reportDateRange"
                              type="daterange"
                              size="small"
                              range-separator="至"
                              start-placeholder="开始日期"
                              end-placeholder="结束日期"
                              style="width: 300px;">
                            </el-date-picker>
                          </div>
                          
                          <el-table :data="pendingReports" style="width: 100%" border>
                            <el-table-column prop="patientName" label="患者姓名" width="120"></el-table-column>
                            <el-table-column prop="recordId" label="病历编号" width="120"></el-table-column>
                            <el-table-column prop="reportType" label="报告类型" width="120"></el-table-column>
                            <el-table-column prop="diagnosis" label="初步诊断"></el-table-column>
                            <el-table-column prop="deadline" label="截止日期" width="180"></el-table-column>
                            <el-table-column label="操作" width="200">
                              <template slot-scope="scope">
                                <el-button size="mini" type="primary" @click="fillReport(scope.row)">填写报告</el-button>
                              </template>
                            </el-table-column>
                          </el-table>
                        </el-tab-pane>
                        
                        <el-tab-pane label="日程安排" name="schedule">
                          <div class="schedule-container">
                            <div class="schedule-sidebar">
                              <div class="schedule-date">
                                <h3>{{ currentDate }}</h3>
                              </div>
                              <div class="schedule-list">
                                <div v-for="(item, index) in scheduleList" :key="index" class="schedule-item" :class="{'active': index === currentScheduleIndex}" @click="currentScheduleIndex = index">
                                  <span class="time">{{ item.time }}</span>
                                  <div class="content">
                                    <div class="title">{{ item.title }}</div>
                                    <div class="desc">{{ item.description }}</div>
                                  </div>
                                </div>
                              </div>
                              <div class="schedule-add">
                                <el-button type="primary" size="small" icon="el-icon-plus" @click="addSchedule">添加日程</el-button>
                              </div>
                            </div>
                            <div class="schedule-main">
                              <el-calendar v-model="calendarDate">
                                <template slot="dateCell" slot-scope="{date, data}">
                                  <div>
                                    <div>{{ data.day.split('-').slice(1).join('-') }}</div>
                                    <div v-if="hasSchedule(data.day)" class="calendar-dot"></div>
                                  </div>
                                </template>
                              </el-calendar>
                            </div>
                          </div>
                        </el-tab-pane>
                      </el-tabs>
                    </div>
                    
                    <!-- 报告生成内容 -->
                    <div v-if="currentContent === 'reportGenerate'">
                      <el-form :model="reportForm" label-width="100px" class="report-form">
                        <el-form-item label="报告类型">
                          <el-select v-model="reportForm.type" placeholder="请选择报告类型" style="width: 100%;">
                            <el-option label="诊断报告" value="diagnosis"></el-option>
                            <el-option label="检查报告" value="examination"></el-option>
                            <el-option label="治疗方案" value="treatment"></el-option>
                          </el-select>
                        </el-form-item>
                        
                        <el-form-item label="选择病例">
                          <el-select v-model="reportForm.recordId" placeholder="请选择关联病历" style="width: 100%;">
                            <el-option 
                              v-for="record in patientRecords" 
                              :key="record.recordId" 
                              :label="`${record.patientName} - ${record.recordId}`" 
                              :value="record.recordId">
                            </el-option>
                          </el-select>
                        </el-form-item>
                        
                        <el-form-item label="诊断结果">
                          <el-input type="textarea" v-model="reportForm.diagnosis" rows="3"></el-input>
                        </el-form-item>
                        
                        <el-form-item label="治疗建议">
                          <el-input type="textarea" v-model="reportForm.treatment" rows="3"></el-input>
                        </el-form-item>
                        
                        <el-form-item label="用药建议">
                          <div class="medicine-list">
                            <div v-for="(med, index) in reportForm.medicines" :key="index" class="medicine-item">
                              <el-input v-model="med.name" placeholder="药品名称" style="width: 200px; margin-right: 10px;"></el-input>
                              <el-input v-model="med.dosage" placeholder="用量" style="width: 150px; margin-right: 10px;"></el-input>
                              <el-input v-model="med.frequency" placeholder="频次" style="width: 150px; margin-right: 10px;"></el-input>
                              <el-button type="danger" icon="el-icon-delete" circle @click="removeMedicine(index)" size="mini"></el-button>
                            </div>
                            <div style="margin-top: 10px;">
                              <el-button type="primary" icon="el-icon-plus" size="small" @click="addMedicine">添加药品</el-button>
                            </div>
                          </div>
                        </el-form-item>
                        
                        <el-form-item label="注意事项">
                          <el-input type="textarea" v-model="reportForm.notes" rows="3"></el-input>
                        </el-form-item>
                        
                        <el-form-item label="随访计划">
                          <el-date-picker
                            v-model="reportForm.followUpDate"
                            type="date"
                            placeholder="选择随访日期">
                          </el-date-picker>
                          <el-input 
                            v-model="reportForm.followUpPlan" 
                            placeholder="随访计划详情"
                            style="width: 70%; margin-left: 10px;">
                          </el-input>
                        </el-form-item>
                        
                        <el-form-item>
                          <el-button type="primary" @click="generateReport">生成报告</el-button>
                          <el-button type="success" @click="previewReport">预览报告</el-button>
                          <el-button @click="resetReportForm">重置</el-button>
                        </el-form-item>
                      </el-form>
                    </div>
                    
                    <!-- 个人中心内容 -->
                    <div v-if="currentContent === 'personalCenter'">
                      <el-row :gutter="20">
                        <el-col :span="8">
                          <el-card shadow="always">
                            <div style="text-align: center; padding: 20px;">
                              <el-avatar :size="100" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"></el-avatar>
                              <h2 style="margin-top: 10px;">{{ doctorInfo.name }}</h2>
                              <p>{{ doctorInfo.position }}</p>
                              <el-button type="primary" plain icon="el-icon-camera" size="small">更换头像</el-button>
                            </div>
                            <el-divider></el-divider>
                            <div class="info-item">
                              <span>工号</span>
                              <span>{{ doctorInfo.doctorId }}</span>
                            </div>
                            <div class="info-item">
                              <span>科室</span>
                              <span>{{ doctorInfo.department }}</span>
                            </div>
                            <div class="info-item">
                              <span>上次登录时间</span>
                              <span>{{ doctorInfo.lastLogin }}</span>
                            </div>
                          </el-card>
                          
                          <el-card shadow="always" style="margin-top: 20px;">
                            <div slot="header" class="clearfix">
                              <span>工作统计</span>
                            </div>
                            <div class="stat-item">
                              <div class="stat-title">本月接诊</div>
                              <div class="stat-value">{{ doctorStats.monthlyVisits }}</div>
                            </div>
                            <div class="stat-item">
                              <div class="stat-title">本月报告</div>
                              <div class="stat-value">{{ doctorStats.monthlyReports }}</div>
                            </div>
                            <div class="stat-item">
                              <div class="stat-title">满意度</div>
                              <div class="stat-value">{{ doctorStats.satisfaction }}%</div>
                            </div>
                          </el-card>
                        </el-col>
                        <el-col :span="16">
                          <el-card shadow="always">
                            <div slot="header" class="clearfix">
                              <span>基本信息</span>
                              <el-button style="float: right; padding: 3px 0" type="text" @click="doctorEditMode = !doctorEditMode">
                                {{ doctorEditMode ? '取消编辑' : '编辑资料' }}
                              </el-button>
                            </div>
                            <el-form :model="doctorInfo" label-width="100px" :disabled="!doctorEditMode">
                              <el-form-item label="姓名">
                                <el-input v-model="doctorInfo.name"></el-input>
                              </el-form-item>
                              <el-form-item label="手机号">
                                <el-input v-model="doctorInfo.phone"></el-input>
                              </el-form-item>
                              <el-form-item label="邮箱">
                                <el-input v-model="doctorInfo.email"></el-input>
                              </el-form-item>
                              <el-form-item label="专业特长">
                                <el-input type="textarea" v-model="doctorInfo.specialty" rows="3"></el-input>
                              </el-form-item>
                              <el-form-item label="个人简介">
                                <el-input type="textarea" v-model="doctorInfo.bio" rows="4"></el-input>
                              </el-form-item>
                              <el-form-item v-if="doctorEditMode">
                                <el-button type="primary" @click="saveDoctorInfo">保存</el-button>
                                <el-button @click="resetDoctorInfo">重置</el-button>
                              </el-form-item>
                            </el-form>
                          </el-card>
                          <el-card shadow="always" style="margin-top: 20px;">
                            <div slot="header" class="clearfix">
                              <span>修改密码</span>
                            </div>
                            <el-form :model="doctorPasswordForm" label-width="100px">
                              <el-form-item label="原密码">
                                <el-input type="password" v-model="doctorPasswordForm.oldPassword" show-password></el-input>
                              </el-form-item>
                              <el-form-item label="新密码">
                                <el-input type="password" v-model="doctorPasswordForm.newPassword" show-password></el-input>
                              </el-form-item>
                              <el-form-item label="确认密码">
                                <el-input type="password" v-model="doctorPasswordForm.confirmPassword" show-password></el-input>
                              </el-form-item>
                              <el-form-item>
                                <el-button type="primary" @click="changeDoctorPassword">修改密码</el-button>
                                <el-button @click="resetDoctorPasswordForm">重置</el-button>
                              </el-form-item>
                            </el-form>
                          </el-card>
                        </el-col>
                      </el-row>
                    </div>
                    
                    <!-- 如果是其他未实现的功能，保留原来的空状态 -->
                    <el-empty v-if="currentContent !== 'workRemind' && currentContent !== 'reportGenerate' && currentContent !== 'personalCenter'" description="功能开发中，敬请期待"></el-empty>
                </div>
                </el-card>
            </div>
          </el-main>
        </el-container>
      </el-container>
    </div>
  </template>
  
  <script>
  export default {
    data() {
      return {
        activeIndex: "1", // 默认选中病历管理
        currentContent: 'recordManage',
        contentTitles: {
          recordManage: '病历管理',
          workRemind: '工作提醒',
          reportGenerate: '报告生成',
          personalCenter: '个人中心'
        },
        searchText: '',
        currentPage: 1,
        pageSize: 10,
        total: 3,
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
        // 工作提醒相关数据
        workActiveTab: 'pendingCases',
        pendingFilter: 'all',
        reportDateRange: '',
        pendingCases: [
          {
            patientName: '陈明',
            patientInfo: '男, 56岁, 高血压',
            visitTime: '2024-04-10 09:30:00',
            description: '血压持续升高，头痛，眩晕',
            priority: '紧急'
          },
          {
            patientName: '刘芳',
            patientInfo: '女, 32岁, 孕妇',
            visitTime: '2024-04-10 10:15:00',
            description: '孕期检查，轻微腹痛',
            priority: '一般'
          },
          {
            patientName: '张伟',
            patientInfo: '男, 45岁, 糖尿病',
            visitTime: '2024-04-10 11:00:00',
            description: '血糖不稳定，乏力',
            priority: '一般'
          }
        ],
        pendingReports: [
          {
            patientName: '李华',
            recordId: 'BL20240004',
            reportType: '诊断报告',
            diagnosis: '冠心病',
            deadline: '2024-04-12 18:00:00'
          },
          {
            patientName: '王芳',
            recordId: 'BL20240005',
            reportType: '治疗方案',
            diagnosis: '胃炎',
            deadline: '2024-04-11 18:00:00'
          }
        ],
        currentDate: '2024年4月10日',
        calendarDate: new Date(),
        currentScheduleIndex: 0,
        scheduleList: [
          {
            time: '09:00',
            title: '门诊',
            description: '接诊3名患者'
          },
          {
            time: '11:00',
            title: '会议',
            description: '科室工作讨论会'
          },
          {
            time: '14:00',
            title: '手术',
            description: '普外科手术'
          }
        ],
        
        // 报告生成相关数据
        reportForm: {
          type: '',
          recordId: '',
          diagnosis: '',
          treatment: '',
          medicines: [
            { name: '', dosage: '', frequency: '' }
          ],
          notes: '',
          followUpDate: '',
          followUpPlan: ''
        },
        
        // 个人中心相关数据
        doctorEditMode: false,
        doctorInfo: {
          doctorId: 'D002',
          name: '李医生',
          position: '主任医师',
          department: '内科',
          phone: '13912345678',
          email: 'doctor@hospital.com',
          specialty: '擅长心血管疾病、高血压、糖尿病等慢性疾病的诊断与治疗',
          bio: '毕业于北京医科大学，从医20年，曾在三甲医院担任科室主任',
          lastLogin: '2024-04-09 18:30:45'
        },
        doctorStats: {
          monthlyVisits: 126,
          monthlyReports: 85,
          satisfaction: 98
        },
        doctorPasswordForm: {
          oldPassword: '',
          newPassword: '',
          confirmPassword: ''
        }
      };
    },
    methods: {
      logout() {
        this.$router.push('/login');
      },
      changeContent(content) {
        this.currentContent = content;
        // 更新激活的菜单项
        switch(content) {
          case 'recordManage': 
            this.activeIndex = "1"; 
            break;
          case 'workRemind': 
            this.activeIndex = "2"; 
            break;
          case 'reportGenerate': 
            this.activeIndex = "3"; 
            break;
          case 'personalCenter': 
            this.activeIndex = "4"; 
            break;
        }
      },
      handleEdit(row) {
        console.log('编辑', row);
        this.$message({
          message: '编辑功能开发中',
          type: 'info'
        });
      },
      handleDelete(row) {
        this.$confirm('此操作将永久删除该记录, 是否继续?', '提示', {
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
      },
      handleSizeChange(val) {
        this.pageSize = val;
        console.log(`每页 ${val} 条`);
      },
      handleCurrentChange(val) {
        this.currentPage = val;
        console.log(`当前页: ${val}`);
      },
      
      // 工作提醒相关方法
      handleCase(row) {
        this.$message({
          message: `开始处理 ${row.patientName} 的病例`,
          type: 'success'
        });
      },
      fillReport(row) {
        this.currentContent = 'reportGenerate';
        this.activeIndex = "3";
        // 自动填充报告表单
        this.reportForm.recordId = row.recordId;
        this.reportForm.diagnosis = row.diagnosis;
        
        this.$message({
          message: '已切换到报告生成页面，请完成报告填写',
          type: 'info'
        });
      },
      hasSchedule(day) {
        // 检查某日期是否有日程安排
        return Math.random() > 0.7; // 为了演示，随机返回
      },
      addSchedule() {
        this.$prompt('请输入日程标题', '添加日程', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputPlaceholder: '请输入日程标题'
        }).then(({ value }) => {
          if (value) {
            this.scheduleList.push({
              time: '16:00',
              title: value,
              description: '新添加的日程'
            });
            this.$message({
              type: 'success',
              message: '日程添加成功'
            });
          }
        }).catch(() => {
          this.$message({
            type: 'info',
            message: '已取消添加'
          });       
        });
      },
      
      // 报告生成相关方法
      addMedicine() {
        this.reportForm.medicines.push({ name: '', dosage: '', frequency: '' });
      },
      removeMedicine(index) {
        this.reportForm.medicines.splice(index, 1);
      },
      generateReport() {
        if (!this.reportForm.recordId || !this.reportForm.type) {
          this.$message({
            message: '请选择病例和报告类型',
            type: 'warning'
          });
          return;
        }
        
        if (!this.reportForm.diagnosis) {
          this.$message({
            message: '请填写诊断结果',
            type: 'warning'
          });
          return;
        }
        
        this.$message({
          message: '报告生成成功',
          type: 'success'
        });
      },
      previewReport() {
        if (!this.reportForm.recordId || !this.reportForm.diagnosis) {
          this.$message({
            message: '请先填写基本诊断信息',
            type: 'warning'
          });
          return;
        }
        
        this.$alert('这里将显示报告预览内容', '报告预览', {
          confirmButtonText: '确定'
        });
      },
      resetReportForm() {
        this.reportForm = {
          type: '',
          recordId: '',
          diagnosis: '',
          treatment: '',
          medicines: [
            { name: '', dosage: '', frequency: '' }
          ],
          notes: '',
          followUpDate: '',
          followUpPlan: ''
        };
        
        this.$message({
          message: '表单已重置',
          type: 'info'
        });
      },
      
      // 个人中心相关方法
      saveDoctorInfo() {
        this.doctorEditMode = false;
        this.$message({
          message: '个人信息保存成功',
          type: 'success'
        });
      },
      resetDoctorInfo() {
        // 重置个人信息
        this.doctorInfo = {
          doctorId: 'D002',
          name: '李医生',
          position: '主任医师',
          department: '内科',
          phone: '13912345678',
          email: 'doctor@hospital.com',
          specialty: '擅长心血管疾病、高血压、糖尿病等慢性疾病的诊断与治疗',
          bio: '毕业于北京医科大学，从医20年，曾在三甲医院担任科室主任',
          lastLogin: '2024-04-09 18:30:45'
        };
        
        this.$message({
          message: '个人信息已重置',
          type: 'info'
        });
      },
      changeDoctorPassword() {
        if (!this.doctorPasswordForm.oldPassword || !this.doctorPasswordForm.newPassword || !this.doctorPasswordForm.confirmPassword) {
          this.$message({
            message: '请填写完整的密码信息',
            type: 'warning'
          });
          return;
        }
        
        if (this.doctorPasswordForm.newPassword !== this.doctorPasswordForm.confirmPassword) {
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
        this.resetDoctorPasswordForm();
      },
      resetDoctorPasswordForm() {
        this.doctorPasswordForm = {
          oldPassword: '',
          newPassword: '',
          confirmPassword: ''
        };
      }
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

  .pagination-container {
    margin-top: 20px;
    text-align: right;
  }
  
  /* 工作提醒样式 */
  .remind-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
  }
  
  .schedule-container {
    display: flex;
    height: 500px;
    margin-top: 20px;
  }
  
  .schedule-sidebar {
    width: 300px;
    border-right: 1px solid #ebeef5;
    margin-right: 20px;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
  }
  
  .schedule-date {
    padding: 10px 0;
    text-align: center;
    border-bottom: 1px solid #ebeef5;
  }
  
  .schedule-date h3 {
    margin: 0;
    color: #303133;
  }
  
  .schedule-list {
    flex: 1;
    overflow-y: auto;
  }
  
  .schedule-item {
    padding: 10px 15px;
    border-bottom: 1px solid #ebeef5;
    cursor: pointer;
    transition: all 0.3s;
    display: flex;
  }
  
  .schedule-item:hover {
    background-color: #f5f7fa;
  }
  
  .schedule-item.active {
    background-color: #ecf5ff;
    color: #409eff;
  }
  
  .schedule-item .time {
    font-weight: bold;
    width: 60px;
  }
  
  .schedule-item .content {
    flex: 1;
  }
  
  .schedule-item .title {
    font-weight: bold;
  }
  
  .schedule-item .desc {
    font-size: 12px;
    color: #909399;
    margin-top: 5px;
  }
  
  .schedule-add {
    padding: 10px;
    border-top: 1px solid #ebeef5;
    text-align: center;
  }
  
  .schedule-main {
    flex: 1;
  }
  
  .calendar-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background-color: #409eff;
    margin: 3px auto 0;
  }
  
  /* 报告生成样式 */
  .report-form {
    padding: 10px;
  }
  
  .medicine-list {
    padding: 10px 0;
  }
  
  .medicine-item {
    display: flex;
    margin-bottom: 10px;
    align-items: center;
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
  
  .stat-item {
    padding: 15px;
    text-align: center;
    border-bottom: 1px solid #ebeef5;
  }
  
  .stat-item:last-child {
    border-bottom: none;
  }
  
  .stat-title {
    font-size: 14px;
    color: #909399;
    margin-bottom: 10px;
  }
  
  .stat-value {
    font-size: 24px;
    font-weight: bold;
    color: #409eff;
  }
  </style>
  