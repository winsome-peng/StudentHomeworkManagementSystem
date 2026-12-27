<template>
	<div>
		<div class="login_view">
			<div class="outTitle_view">
				<div class="outTilte">基于web的学生作业管理系统登录</div>
			</div>
			<el-form :model="loginForm" class="login_form">
				<div class="list_item" v-if="loginType==1">
					<div class="list_label">
						账号：
					</div>
					<input class="list_inp" v-model="loginForm.username" placeholder="请输入账号" />
				</div>
				<div class="list_item" v-if="loginType==1">
					<div class="list_label">
						密码：
					</div>
					<input class="list_inp" v-model="loginForm.password" type="password" placeholder="请输入密码" @keydown.enter.native="handleLogin" />
				</div>
				<div class="list_type" v-if="userList.length>1">
					<div class="list_label">
						用户类型：
					</div>
				  <el-select v-model="loginForm.role" placeholder="请选择用户类型">
				    <el-option v-for="(item,index) in userList" :label="item.roleName" :value="item.roleName"></el-option>
				  </el-select>
				</div>
				<div class="remember_view" v-if="loginType==1">
					<el-checkbox v-model="rememberPassword" size="large">记住密码</el-checkbox>
				</div>
				<div class="btn_view">
					<el-button class="login" v-if="loginType==1" type="success" @click="handleLogin">登录</el-button>
					<el-button class="register" type="primary" @click="handleRegister('xuesheng')">注册学生</el-button>
				</div>
			</el-form>
		</div>
	</div>
</template>
<script setup>
	import {
		ref,
		getCurrentInstance,
		nextTick,
		onMounted,
	} from "vue";
	import menu from '@/utils/menu'
	import { useRoute } from 'vue-router'
	const route = useRoute()
	const userList = ref([
		{ roleName: '学生', tableName: 'xuesheng' },
		{ roleName: '教师', tableName: 'jiaoshi' }
	])
	const menus = ref([])
	const loginForm = ref({
		role: '学生',
		username: '',
		password: ''
	})
	const tableName = ref('')
	const loginType = ref(1)
	//是否记住密码
	const rememberPassword = ref(true)
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	//注册
    const handleRegister = (tableName) => {
    	context?.$router.push(`/${tableName}Register`)
    	
    }
	const handleLogin = () => {
		if (!loginForm.value.username) {
			context?.$toolUtil.message('请输入用户名', 'error')
			
			return;
		}
		if (!loginForm.value.password) {
			context?.$toolUtil.message('请输入密码', 'error')
			
			return;
		}
		if (userList.value.length > 1) {
			if (!loginForm.value.role) {
				context?.$toolUtil.message('请选择角色', 'error')
				return;
			}
			// 直接从固定身份列表中取登录表名
			const matched = userList.value.find(item => item.roleName === loginForm.value.role)
			tableName.value = matched ? matched.tableName : ''
			if (!tableName.value) {
				context?.$toolUtil.message('未找到该身份的登录入口', 'error')
				return;
			}
		} else {
			tableName.value = userList.value[0].tableName;
			loginForm.value.role = userList.value[0].roleName;
		}
		login()
	}
	const login = () => {
		context?.$http({
			url: `${tableName.value}/login?username=${loginForm.value.username}&password=${loginForm.value.password}`,
			method: 'post'
		}).then(res => {
			//是否保存当前账号密码至缓存
			if (rememberPassword.value) {
				let loginForm1 = JSON.parse(JSON.stringify(loginForm.value))
				delete loginForm1.code
				context?.$toolUtil.storageSet("frontLoginForm", JSON.stringify(loginForm1));
			} else {
				context?.$toolUtil.storageRemove("frontLoginForm")
			}
			context?.$toolUtil.storageSet("frontToken", res.data.token);
			context?.$toolUtil.storageSet("frontRole", loginForm.value.role);
			context?.$toolUtil.storageSet("frontSessionTable", tableName.value);
			let path = context?.$toolUtil.storageGet('toPath')
			if (path) {
				context?.$router.push(path)
				context?.$toolUtil.storageRemove('toPath')
				return
			}
			context?.$router.push(`/index/${tableName.value}Center`)
		},err=>{
		})
	}
	//获取菜单
	const getMenu= async ()=> {
		let arr = menu.list()
		if(!arr){
			let res = await context?.$http.get("menu/list")
			context?.$toolUtil.storageSet("menus", res.data.data.list[0].menujson);
			arr = JSON.parse(res.data.data.list[0].menujson)
		}
		menus.value = arr
		// 菜单数据仅用于布局权限缓存
		context?.$toolUtil.storageSet("menus", JSON.stringify(arr))
    }
	//初始化
	const init = async () => {
		// 接收管理端统一登录页传来的学生登录状态，随后立即清理地址栏参数
		const token = route.query.token
		if (typeof token === 'string' && token) {
			context?.$toolUtil.storageSet('frontToken', token)
			context?.$toolUtil.storageSet('frontRole', '学生')
			context?.$toolUtil.storageSet('frontSessionTable', 'xuesheng')
			context?.$toolUtil.storageRemove('toPath')
			await context?.$router.replace('/index/home')
			return
		}
		window.location.replace(`${window.location.protocol}//${window.location.hostname}:8081/#/login`)
	}
	onMounted(()=>{
		init()
	})
</script>

<style lang="scss" scoped>
	.login_view {
		flex-direction: column;
		display: flex;
		min-height: 100vh;
		justify-content: center;
		align-items: center;
		position: relative;
		background:
			radial-gradient(circle at 12% 18%, rgba(139, 158, 146, .20), transparent 42%),
			radial-gradient(circle at 88% 82%, rgba(199, 154, 150, .16), transparent 46%),
			linear-gradient(135deg, #F3F2ED 0%, #ECEBE5 50%, #F5F4EF 100%);
		// 标题盒子
		.outTitle_view {
			border-radius: 0;
			padding: 0;
			margin: 0 0 28px;
			background: transparent;
			display: flex;
			width: auto;
			border-width: 0;
			justify-content: center;
			border-style: solid;
			height: auto;
			.outTilte {
				border: 0px solid #fff;
				border-radius: 0px;
				padding: 0;
				color: #4A4F4C;
				font-size: 28px;
				font-weight: 600;
				letter-spacing: 1px;
				line-height: 1.5;
				text-align: center;
			}
		}
		// 表单盒子
		.login_form {
			padding: 44px 40px 30px;
			margin: 0;
			display: flex;
			flex-direction: column;
			border-color: transparent;
			flex-wrap: nowrap;
			border-radius: 20px;
			box-shadow: 0 20px 56px rgba(74, 79, 76, .12);
			background: #FAF9F6;
			border: 1px solid #EAE8E1;
			width: 420px;
			justify-content: center;
			border-width: 0px;
			position: relative;
			border-style: solid;
		}
		// item盒子
		.list_item {
			margin: 0 0 18px;
			display: flex;
			width: 100%;
			align-items: center;
			// label
			.list_label {
				padding: 0 12px 0 0;
				color: #6E7571;
				width: 70px;
				font-size: 14px;
				text-align: right;
			}
			// 输入框
			.list_inp {
				border: 1px solid #E3E1DA;
				border-radius: 10px;
				padding: 0 14px;
				color: #4A4F4C;
				background: #F7F6F2;
				width: calc(100% - 70px);
				line-height: 44px;
				height: 44px;
				outline: none;
				transition: all .2s ease;
			}
			.list_inp:focus {
				border-color: #8B9E92;
				background: #fff;
				box-shadow: 0 0 0 3px rgba(139, 158, 146, .16);
			}
			.list_inp::placeholder {
				color: #A5ABA7;
			}
		}
		.list_type {
			margin: 0 0 18px;
			display: flex;
			width: 100%;
			align-items: center;
			.list_label {
				padding: 0 12px 0 0;
				color: #6E7571;
				width: 70px;
				font-size: 14px;
				text-align: right;
			}
			// 下拉框样式
			:deep(.el-select) {
				width: calc(100% - 70px);
				.component-width-select {
					width: 100%;
				}
				.el-select__wrapper {
					min-height: 44px;
					border-radius: 10px;
					background: #F7F6F2;
					box-shadow: 0 0 0 1px #E3E1DA inset;
				}
				.el-select__wrapper.is-focused {
					background: #fff;
					box-shadow: 0 0 0 2px rgba(139, 158, 146, .30) inset !important;
				}
			}
		}
		// 记住密码样式
		.remember_view {
			padding: 0;
			margin: 0 0 6px;
			width: 100%;
			text-align: left;
			order: 9;
		
			// 未选中样式
			:deep(.el-checkbox) {
				margin: 0;
				display: flex;
				width: 100%;
				justify-content: flex-start;
				align-items: center;
				// 复选框
				.el-checkbox__inner {
					border: 1px solid #D5D2C8;
					background: #fff;
					border-radius: 4px;
				}
				// 提示文字
				.el-checkbox__label{
					color: #7A827D;
				}
			}
			// 选中样式
			:deep(.is-checked) {
				//复选框
				.el-checkbox__inner {
					background-color: #8B9E92;
					border-color: #8B9E92;
				}
				// 提示文字
				.el-checkbox__label{
					color: #6F8378;
				}
			}
		}
		// 按钮盒子
		.btn_view {
			padding: 0;
			margin: 18px 0 0;
			display: flex;
			width: 100%;
			align-items: center;
			gap: 12px;
			flex-wrap: nowrap;
			order: 10;
			// 登录
			.login {
				border: 0;
				cursor: pointer;
				border-radius: 10px;
				padding: 0 24px;
				box-shadow: 0 10px 22px rgba(139, 158, 146, .30);
				margin: 0;
				color: #fff;
				background: linear-gradient(135deg, #9CB0A4 0%, #8B9E92 100%);
				flex: 1;
				font-size: 16px;
				height: 46px;
				transition: all .2s ease;
			}
			.login:hover {
				background: linear-gradient(135deg, #A9BAB0 0%, #7C9084 100%);
				transform: translateY(-1px);
			}
			// 注册
			.register {
				border: 1px solid #C3D0C7;
				cursor: pointer;
				border-radius: 10px;
				padding: 0 18px;
				box-shadow: none;
				margin: 0;
				color: #6F8378;
				background: #EAF0EC;
				width: auto;
				font-size: 15px;
				height: 46px;
				transition: all .2s ease;
			}
			.register:hover {
				background: #DCE5DF;
				border-color: #8B9E92;
			}
		}
	}

</style>