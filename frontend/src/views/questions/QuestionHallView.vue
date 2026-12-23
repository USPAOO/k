<!--
所属模块：问题 F02
文件职责：问题大厅、课程状态筛选与分页。
对应计划：plan.md 第8步。
-->
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getQuestions } from '../../api/questions'
import { getCourses } from '../../api/courses'
import { QUESTION_STATUS_OPTIONS, statusLabel, statusTagType } from '../../constants/questionStatus'

const router = useRouter()

// 筛选条件
const filters = ref({ courseId: null, status: '', page: 1, size: 10 })
// 列表数据与分页信息
const list = ref([])
const total = ref(0)
const loading = ref(false)
// 课程下拉选项
const courses = ref([])

// 加载问题列表
async function load() {
  loading.value = true
  try {
    const data = await getQuestions({
      courseId: filters.value.courseId || undefined,
      status: filters.value.status || undefined,
      page: filters.value.page,
      size: filters.value.size,
    })
    list.value = data.list
    total.value = data.total
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// 筛选条件变化时回到第一页重新查询
function search() {
  filters.value.page = 1
  load()
}

// 页码变化
function handlePageChange(page) {
  filters.value.page = page
  load()
}

onMounted(async () => {
  try {
    courses.value = await getCourses()
  } catch (e) {
    console.error(e)
  }
  load()
})
</script>

<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>问题大厅</span>
        <el-button type="primary" @click="router.push('/app/questions/create')">发布问题</el-button>
      </div>
    </template>

    <!-- 筛选区 -->
    <div class="filters">
      <el-select v-model="filters.courseId" placeholder="全部课程" clearable style="width: 180px" @change="search">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
        <el-option v-for="o in QUESTION_STATUS_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
      </el-select>
    </div>

    <!-- 问题列表 -->
    <el-table :data="list" v-loading="loading" empty-text="暂无问题" @row-click="(row) => router.push(`/app/questions/${row.id}`)">
      <el-table-column prop="title" label="标题" min-width="240" />
      <el-table-column prop="courseName" label="课程" width="140" />
      <el-table-column prop="studentName" label="提问人" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="180" />
    </el-table>

    <!-- 分页 -->
    <el-pagination
      class="pager"
      layout="total, prev, pager, next"
      :total="total"
      :page-size="filters.size"
      :current-page="filters.page"
      @current-change="handlePageChange"
    />
  </el-card>
</template>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.filters {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
:deep(.el-table__row) {
  cursor: pointer;
}
</style>
