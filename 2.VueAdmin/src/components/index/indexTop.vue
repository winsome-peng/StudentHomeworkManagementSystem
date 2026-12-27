<template>
	<div class="top_view">
		<div class="top_left_view">
			<div class="fold_view" @click="toggleClick">
				<el-icon class="icons">
					<Fold v-if="!collapse" />
					<Expand v-else />
				</el-icon>
			</div>
		</div>

		<div class="projectTitle">基于web的学生作业管理系统</div>
		<div class="top_right_view">
			<el-dropdown class="avatar-container right-menu-item" trigger="hover">
				<div class="avatar-wrapper">
					<div class="nickname">欢迎 {{$toolUtil.storageGet('adminName')}}</div>
					<el-icon class="el-icon--right">
						<arrow-down />
					</el-icon>
				</div>
				<template #dropdown>
					<el-dropdown-menu slot="dropdown">
						<el-dropdown-item @click="centerClick" v-if="roleName!='管理员'">
							个人中心
						</el-dropdown-item>
						<el-dropdown-item @click="updatepasswordClick">
							修改密码
						</el-dropdown-item>
						<el-dropdown-item>
							<span style="display:block;" @click="onLogout">退出登录</span>
						</el-dropdown-item>
					</el-dropdown-menu>
				</template>
			</el-dropdown>
		</div>
	</div>
</template>

<script setup>
	import axios from 'axios'
	import {
		ElMessageBox
	} from 'element-plus'
	import {
		toRefs,
		defineEmits,
		getCurrentInstance,
		ref,
		onBeforeUnmount
	} from 'vue';
	import { useStore } from 'vuex'
	const store = useStore()
	import {
		useRouter
	} from 'vue-router';
	const props = defineProps({
		collapse: Boolean
	})
	const {
		collapse,
		
	} = toRefs(props)
	
	const router = useRouter()
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	const emit = defineEmits(['collapseChange'])
	const role = context?.$toolUtil.storageGet('sessionTable')
	const roleName = context?.$toolUtil.storageGet('role')
	const toggleClick = () => {
		emit('collapseChange')
	}
	const getSession = () => {
		if (!role) return
		context?.$http({
			url: `${role}/session`,
			method: 'get'
		}).then(res=>{
			context?.$toolUtil.storageSet('userid',res.data.data.id)
		}).catch(() => {})
	}
	// 退出登录
	const onLogout = () => {
		let toolUtil = context?.$toolUtil
		store.dispatch('delAllCachedViews')
		store.dispatch('delAllVisitedViews')
		toolUtil.storageClear()
		router.replace({
			name: "login"
		});
	}
	// 个人中心
	const centerClick = () => {
		if (role == 'users') {
			router.push(`/updatepassword`)
			return
		}
		router.push(`/${role}Center`)
	}
	// 修改密码
	const updatepasswordClick = () => {
		router.push(`/updatepassword`)
	}
	getSession()
</script>

<style lang="scss" scoped>
	// 总盒子
	.top_view {
		z-index: 9;
		background-size: cover;
		color: #4A4F4C;
		display: flex;
		font-size: 24px;
		background-position: right center;
		background-color: #FAF9F6;
		background-repeat: no-repeat;
		top: 0;
		left: 0;
		width: 100%;
		justify-content: space-between;
		align-items: center;
		position: fixed;
		background-image: none;
		border-bottom: 1px solid #E3E1DA;
		box-shadow: 0 2px 10px rgba(74, 79, 76, .04);
		height: 54px;
		// 左边盒子
		.top_left_view {
			left: calc(100vw - 260px);
			display: flex;
			width: 300px;
			position: relative;
			align-items: center;
			height: 100%;
			// 折叠按钮盒子
			.fold_view {
				padding: 0 15px;
				color: #6F8378;
				cursor: pointer;
				// 图标
				.icons {
				}
			}
		}
		// 标题
		.projectTitle{
			left: 60px;
			color: #4A4F4C;
			font-size: 18px;
			font-weight: 600;
			letter-spacing: .5px;
			position: absolute;
		}
		// 右部盒子
		.top_right_view{
			border: none;
			display: flex;
			width: 300px;
			justify-content: flex-end;
			position: relative;
			right: 300px;
			height: 100%;
			// 头像盒子
			.avatar-container {
				cursor: pointer;
				border: none!important;
				margin: 0 30px 0 0;
				color: #6E7571;
				display: flex;
				align-items: center;
				height: 50px;
				.avatar-wrapper {
					margin: 5px 0 0;
					display: flex;
					position: relative;
					align-items: center;
					// 昵称
					.nickname {
						cursor: pointer;
						color: #6E7571;
						font-size: 14px;
						line-height: 44px;
					}
					// 图标
					.el-icon--right {
						color: #7A827D;
					}
				}
			}
		}
	}
	// 下拉盒子
	.el-dropdown-menu{
		background: #FAF9F6;
		border: 1px solid #E3E1DA;
		min-width: 100px;
		// 下拉盒子itme
		:deep(.el-dropdown-menu__item){
			color: #6E7571;
			background: none;
		}
		// item悬浮
		:deep(.el-dropdown-menu__item:hover){
			color: #fff;
			background: #8B9E92;
		}
	}
	
</style>
