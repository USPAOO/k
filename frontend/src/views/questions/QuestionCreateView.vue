<!--
所属模块：问题 F02
文件职责：发布问题页面。
对应计划：plan.md 第8步。
-->
<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createQuestion } from '../../api/questions'
import { getCourses } from '../../api/courses'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)
const courses = ref([])

// 表单数据
const form = reactive({ courseId: null, title: '', content: '' })

// 与后端 @Size 一致的校验规则
const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  title: [
    { required: true, message: '标题不能为空', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度需为5—100个字符', trigger: 'blur' },
  ],
  content: [
    { required: true, message: '问题内容不能为空', trigger: 'blur' },
    { min: 10, max: 5000, message: '问题内容长度需为10—5000个字符', trigger: 'blur' },
  ],
}

// 提交发布
async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const { id } = await createQuestion(form)
      ElMessage.success('发布成功')
      router.push(`/app/questions/${id}`)
    } catch (e) {
      console.error(e)
    } finally {
      submitting.value = false
    }
  })
}

onMounted(async () => {
  try {
    courses.value = await getCourses()
  } catch (e) {
    console.error(e)
  }
})
</script>

<template>
  <el-card>
    <template #header>发布问题</template>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" style="max-width: 720px">
      <el-form-item label="课程" prop="courseId">
        <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%">
          <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="简要概括你的问题" maxlength="100" show-word-limit />
      </el-form-item>
      <el-form-item label="问题内容" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="8"
          placeholder="详细描述问题、已尝试的方法和期望的结果"
          maxlength="5000"
          show-word-limit
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="submit">提交</el-button>
        <el-button @click="router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>
