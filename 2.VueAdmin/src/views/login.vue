<template>
	<div>
		<div class="login_view">
			<el-form :model="loginForm" class="login_form">
				<div class="title_view">基于web的学生作业管理系统登录</div>
				<div class="tabView" v-if="userList.length>1">
					<div class="tab" :style="{'width':`calc(100% / ${userList.length})`}"
						:class="loginForm.role==item.roleName?'tabActive':''" v-for="(item,index) in userList"
						:key="index" @click="tabClick(item.roleName)">{{item.roleName}}</div>
				</div>
				<div class="list_item" v-if="loginType==1">
					<input class="list_inp" v-model="loginForm.username" placeholder="请输入账号" />
				</div>
				<div class="list_item" v-if="loginType==1">
					<input class="list_inp" v-model="loginForm.password" type="password" placeholder="请输入密码" @keydown.enter.native="handleLogin"  />
				</div>
				<div class="btn_view">
					<el-button class="login" v-if="loginType==1" type="success" @click="handleLogin">登录</el-button>
					<el-button class="register" type="primary" @click="handleRegister">{{ loginForm.role === '学生' ? '注册学生' : '注册教师' }}</el-button>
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

	const userList = ref([
		{ roleName: '管理员', tableName: 'users' },
		{ roleName: '教师', tableName: 'jiaoshi' },
		{ roleName: '学生', tableName: 'xuesheng' }
	])
	const menus = ref([])
	const loginForm = ref({
		role: '管理员',
		username: '',
		password: ''
	})
	const tableName = ref('')
	const loginType = ref(1)
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	// 用户端地址沿用当前访问主机，便于组员通过局域网访问
	const userOrigin = `${window.location.protocol}//${window.location.hostname}:8082`
	//注册
    const handleRegister = () => {
		if (loginForm.value.role === '学生') {
			window.location.href = `${userOrigin}/#/xueshengRegister`
			return
		}
    	context?.$router.push('/jiaoshiRegister')
    }
	//登录用户tab切换
	const tabClick = (role) => {
		loginForm.value.role = role
		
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
			// 学生登录成功后跳转用户端，并通过 hash 交接登录状态
			if (tableName.value === 'xuesheng') {
				const query = new URLSearchParams({
					token: res.data.token,
					username: loginForm.value.username
				})
				window.location.href = `${userOrigin}/#/login?${query.toString()}`
				return
			}
			context?.$toolUtil.storageSet("Token", res.data.token);
			context?.$toolUtil.storageSet("role", loginForm.value.role);
			context?.$toolUtil.storageSet("sessionTable", tableName.value);
			context?.$toolUtil.storageSet("adminName", loginForm.value.username);
			context?.$router.push('/')
		}, err => {
		})
	}
	//获取菜单
	const getMenu=()=> {
      let params = {
        page: 1,
        limit: 1,
        sort: 'id',
      }

      context?.$http({
        url: "menu/list",
        method: "get",
        params: params
      }).then(res => {
          menus.value = JSON.parse(res.data.data.list[0].menujson)
          // 菜单数据仅用于布局权限缓存
          context?.$toolUtil.storageSet("menus", JSON.stringify(menus.value));
      })
    }
	//初始化
	const init = () => {
		getMenu();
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
			radial-gradient(circle at 14% 18%, rgba(139, 158, 146, .22), transparent 44%),
			radial-gradient(circle at 86% 82%, rgba(199, 154, 150, .18), transparent 46%),
			linear-gradient(135deg, #F3F2ED 0%, #EDECE6 55%, #F5F4EF 100%);
		// 表单盒子
		.login_form {
			padding: 44px 40px 32px;
			box-shadow: 0 20px 56px rgba(74, 79, 76, .12);
			margin: 0;
			flex-direction: column;
			max-width: 420px;
			background: #FAF9F6;
			display: flex;
			width: 420px;
			min-height: auto;
			box-sizing: border-box;
			height: auto;
			border-radius: 20px;
			border: 1px solid #EAE8E1;
		}
		.title_view {
			padding: 0 0 26px;
			color: #4A4F4C;
			font-weight: 600;
			width: 100%;
			font-size: 22px;
			letter-spacing: .5px;
			text-align: center;
		}
		// item盒子
		.list_item {
			margin: 16px auto 0;
			display: flex;
			width: 100%;
			justify-content: flex-start;
			align-items: center;
			// 输入框
			.list_inp {
				border: 1px solid #E3E1DA;
				border-radius: 10px;
				padding: 0 14px;
				color: #4A4F4C;
				background: #F7F6F2;
				width: 100%;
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
		// 用户类型样式
		.tabView{
			padding: 4px;
			display: flex;
			width: 100%;
			margin-bottom: 6px;
			background: #F1F0EC;
			border-radius: 10px;
			// 默认样式
			.tab{
				cursor: pointer;
				color: #6E7571;
				background: transparent;
				border-radius: 8px;
				width: auto;
				font-size: 14px;
				line-height: 36px;
				text-align: center;
				height: 36px;
				transition: all .2s ease;
			}
			// 选中样式
			.tabActive{
				cursor: pointer;
				color: #fff;
				font-weight: 600;
				background: #8B9E92;
				border-radius: 8px;
				width: auto;
				line-height: 36px;
				text-align: center;
			}
		}
		// 按钮盒子
		.btn_view {
			padding: 0;
			margin: 26px auto 0;
			display: flex;
			width: 100%;
			justify-content: flex-start;
			align-items: center;
			flex-wrap: wrap;
			order: 5;
			gap: 12px;
			// 登录
			.login {
				border: 0;
				cursor: pointer;
				border-radius: 10px;
				padding: 0 24px;
				margin: 0;
				outline: none;
				color: #fff;
				background: linear-gradient(135deg, #9CB0A4 0%, #8B9E92 100%);
				box-shadow: 0 10px 22px rgba(139, 158, 146, .30);
				font-weight: 600;
				flex: 1;
				width: auto;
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
				margin: 0;
				outline: none;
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
				color: #5E7268;
			}
		}
	}

</style>