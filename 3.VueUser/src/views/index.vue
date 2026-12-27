<template>
	<div class="home">
		<div class="index_top">
			<div class="index_top_title">基于web的学生作业管理系统</div>
			<div class="index_top_right">
				<template v-if="Token">
					<div v-if="date&&weather.city" class="weather_time_view">
						<div class="weather">
							<div class="city">{{weather.city}}</div>
							<div class="wea">
								{{weather.wea}} | {{weather.tem}}℃
							</div>
						</div>
						<div class="time">
							<div class="date">{{date}}</div>
							<div class="timer">{{timer}}</div>
						</div>
					</div>
				</template>
				<el-button v-if="!Token" type="success" icon="User" circle @click="loginClick" />
				<el-button v-if="Token" type="danger" icon="SwitchButton" circle @click="loginOut" />
			</div>
		</div>
		<el-scrollbar class="contain_view">
			<el-scrollbar wrap-class="scrollbar-wrapper" class="menu_scrollbar">
				<el-menu :default-openeds="[]" :unique-opened="true" :default-active="menuIndex" class="menu_view"
					mode="horizontal" :ellipsis="false" @select="menuChange">
					<el-menu-item class="first_item" index="0" @click="menuHandler('/')">
						<template #title>
							<span>首页</span>
						</template>
					</el-menu-item>
					<template v-for="(menu,index) in menuList" :key="menu.menu">
						<el-sub-menu v-if="menu.child.length>1" :index="index+2+''" class="first_item">
							<template #title>
								<span>{{ menu.name }}</span>
							</template>
							<el-menu-item class="menu_item_view" v-for=" (child,sort) in menu.child" :key="sort"
								:index="(index+2)+'-'+sort" @click="menuHandler(child.url)">{{ child.name }}
							</el-menu-item>
						</el-sub-menu>
						<el-menu-item v-else :index="index+2+''" class="first_item" @click="menuHandler(menu.child[0].url)">
							<template #title>
								<span>{{menu.child[0].name}}</span>
							</template>
						</el-menu-item>
					</template>
					<el-menu-item v-if="Token" class="first_item" index="center" @click="menuHandler('center')">
						<template #title>
							<span>个人中心</span>
						</template>
					</el-menu-item>
				</el-menu>
			</el-scrollbar>
			<router-view />
			<el-backtop :right="100" :bottom="100" />
			<div class="bottom_view">
				<div class="bottom_desc">基于web的学生作业管理系统 · 学生作业管理课程设计</div>
			</div>
		</el-scrollbar>
	</div>
</template>
<script setup>
	import menu from '@/utils/menu'
	import axios from 'axios'
	import {
		ref,
		onBeforeUnmount,
		getCurrentInstance,
		nextTick,
		computed,
		watch,
	} from 'vue';
	import {
		useRouter
	} from 'vue-router';
	import {
		useStore
	} from 'vuex';
	const router = useRouter()
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	const Token = ref('')
	const weather = ref({})
	const date = ref('')
	const timer = ref('')
	const interval = ref(null)
	const getWeather = () => {
		axios({
			method: 'get',
			url: 'http://v0.yiketianqi.com/free/day?appid=YOUR_APPID&appsecret=YOUR_APPSECRET&city=北京'
		}).then(res => {
			weather.value = res.data
		})
	}
	watch(() => router.currentRoute.value,() => {
		Token.value = context?.$toolUtil.storageGet('frontToken')
		// 获取默认菜单index
		menuIndex.value = context?.$toolUtil.storageGet('menuIndex')?context?.$toolUtil.storageGet('menuIndex'): '0'
	})
	onBeforeUnmount(() => {
		clearInterval(interval.value)
	})
	// 默认菜单index
	const menuIndex = ref('0')
	const init = () => {
		// 获取默认菜单index
		menuIndex.value = context?.$toolUtil.storageGet('menuIndex')?context?.$toolUtil.storageGet('menuIndex'): '0'
		// 获取菜单
		getMenu()
		// 赋值token
		Token.value = context?.$toolUtil.storageGet('frontToken')
		// 时间
		interval.value = setInterval(() => {
			date.value = context?.$toolUtil.getCurDate()
			timer.value = context?.$toolUtil.getCurDateTime().split(' ')[1]
		}, 1000)
		// 天气
		getWeather()
		if(Token.value){
			getSession()
		}
	}
	// 切换菜单保存index
	const menuChange = (e)=>{
		context?.$toolUtil.storageSet('menuIndex',e)
	}
	const menuList = ref([])
	const role = ref('')
	const getMenu = () => {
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
			context?.$toolUtil.storageSet("menus", res.data.data.list[0].menujson);
		})
		menuList.value = context?.$config.menuList
	}
	const loginClick = () => {
		window.location.href = `${window.location.protocol}//${window.location.hostname}:8081/#/login`
	}
	const loginOut = () => {
		context?.$toolUtil.message('退出成功', 'success')
		context?.$toolUtil.storageClear()
		Token.value = ''
		window.location.href = `${window.location.protocol}//${window.location.hostname}:8081/#/login`
	}
	//菜单跳转
	const menuHandler = (name) => {
		if (name == 'center') {
			router.push(`/index/${context?.$toolUtil.storageGet('frontSessionTable')}Center`)
			return
		}
		router.push(name)
	}
	// 获取用户信息
	const getSession = () =>{
		context?.$http({
			url: `${context?.$toolUtil.storageGet('frontSessionTable')}/session`,
			method:'get'
		}).then(res=>{
			context?.$toolUtil.storageSet('userid',res.data.data.id)
			if(context?.$toolUtil.storageGet('frontSessionTable') == 'xuesheng'){
				context?.$toolUtil.storageSet("frontName", res.data.data.xuehao)
			}
			if(context?.$toolUtil.storageGet('frontSessionTable') == 'xuesheng'){
				context?.$toolUtil.storageSet('headportrait',res.data.data.touxiang)
			}
			if(context?.$toolUtil.storageGet('frontSessionTable') == 'jiaoshi'){
				context?.$toolUtil.storageSet("frontName", res.data.data.jiaoshigonghao)
			}
			if(context?.$toolUtil.storageGet('frontSessionTable') == 'jiaoshi'){
				context?.$toolUtil.storageSet('headportrait',res.data.data.touxiang)
			}
		})
	}
	init()
</script>
<style lang="scss" scoped>
	/* 头部 */
	.index_top {
		padding: 0 24px;
		z-index: 1002;
		color: #4A4F4C;
		display: flex;
		box-sizing: border-box;
		overflow: hidden;
		left: calc((100% - 1200px)/2);
		background: rgba(255, 255, 255, .94);
		backdrop-filter: blur(10px);
		width: 1200px;
		justify-content: flex-end;
		align-items: center;
		position: fixed;
		height: 64px;
		border-radius: 0 0 14px 14px;
		box-shadow: 0 8px 24px rgba(74, 79, 76, .08);
		.index_top_title {
			padding: 0px;
			color: #4A4F4C;
			top: 0px;
			left: calc((100% - 1200px)/2 + 24px);
			background: none;
			font-weight: 600;
			display: inline-block;
			font-size: 22px;
			letter-spacing: .5px;
			line-height: 64px;
			position: absolute;
			text-align: center;
			height: 64px;
		}
		.index_top_right {
			display: flex;
			align-items: flex-start;
			float: right;
			// 天气时间盒子
			.weather_time_view {
				margin: 15px 20px 0;
				display: none;
				// 天气城市盒子
				.weather {
					border: 0px solid #fff;
					padding: 0 20px;
					flex-direction: row;
					display: flex;
					font-size: 14px;
					border-width: 0 0px 0 0;
					line-height: 1;
					justify-content: center;
					align-items: center;
					// 城市
					.city {
						padding: 0 0 0px;
					}
					// 天气
					.wea {
					}
				}
				// 时间盒子
				.time {
					padding: 0 20px;
					flex-direction: row;
					display: flex;
					font-size: 14px;
					line-height: 1;
					justify-content: center;
					align-items: center;
					// 日期
					.date {
						padding: 0px;
						margin: 0 10px 0 0;
					}
					// 时间
					.timer {
						color: #7A827D;
					}
				}
			}
		}
		// 登录按钮
		:deep(.el-button--success) {
			border: 0px solid #ffffff;
			border-radius: 100%;
			padding: 0px 5px;
			margin: 0px 2px 0 0;
			color: #8B9E92;
			background: #EAF0EC;
			font-size: 22px;
			line-height: 64px;
		}
		:deep(.el-button--success:hover) {
			background: #DCE5DF;
		}
		// 登出按钮
		:deep(.el-button--danger) {
			border: 0px solid #999;
			padding: 0px 5px;
			margin: 0px 0 0;
			color: #B97A75;
			background: #F5E7E6;
			font-size: 22px;
			line-height: 64px;
		}
		:deep(.el-button--danger:hover) {
			background: #EED8D6;
		}
	}
	// 轮播盒子
	// 底部
	.bottom_view {
		padding: 24px calc((100% - 1200px)/2);
		margin: 20px auto 0;
		color: #A5ABA7;
		background: transparent;
		display: flex;
		width: 100%;
		font-size: 13px;
		min-height: 64px;
		justify-content: center;
		align-items: center;
		// 联系方式/版权
		.bottom_desc {
			margin: 0;
			color: inherit;
			font-size: inherit;
			line-height: 1;
			letter-spacing: .5px;
		}
	}
	
	
	

	.contain_view {
		padding: 128px 0 0;
		margin: 0;
		background: linear-gradient(180deg, #ECEBE5 0%, #F1F0EC 320px, #F1F0EC 100%);
		position: inherit;
		height: 100vh;
	}
	.el-aside {
		transition: width 0.15s;
		-webkit-transition: width 0.15s;
		-moz-transition: width 0.15s;
		-webkit-transition: width 0.15s;
		-o-transition: width 0.15s;
	}
	.el-sub-menu__hide-arrow{
		display: block !important;
	}
	.menu_scrollbar {
		padding: 0 calc((100% - 1200px)/2);
		margin: 64px auto 0;
		z-index: 1000;
		display: flex;
		border-color: transparent;
		clip-path: none;
		top: 0;
		background: none;
		width: 100%;
		justify-content: center;
		border-width: 0 0 0px 0;
		align-items: flex-end;
		position: fixed;
		border-style: solid;
		height: auto;
	}
	// 总盒子
	.menu_view {
		border: 1px solid #EAE8E1;
		border-radius: 0 0 14px 14px;
		padding: 0 40px;
		background: #fff;
		box-shadow: 0 8px 24px rgba(74, 79, 76, .06);
		display: flex;
		justify-content: center;
		min-width: 1200px;
		// 一级菜单
		:deep(.first_item) {
			border: 0;
			cursor: pointer;
			padding: 0 18px;
			margin: 0 4px;
			color: #6E7571;
			white-space: nowrap;
			font-weight: 500;
			font-size: 16px;
			border-color: transparent;
			line-height: 63px;
			transition: all .2s ease;
			border-radius: 10px;
			background: none;
			border-width: 0;
			border-style: solid;
			list-style: none;
			min-width: 76px;
			height: 63px;
			
			.el-sub-menu__title:hover{
				background: none !important;
				color: #8B9E92 !important;
			}
			// 图标
		
			// 标题
			.el-sub-menu__title,
			span {
				padding: 0 10px !important;
				color: inherit !important;
				vertical-align: middle !important;
				font-size: 16px !important;
			}
		
			//箭头
			.el-sub-menu__icon-arrow {
				margin: -3px 10px 0 0;
				color: inherit;
				vertical-align: middle;
				font-size: 12px;
				position: static;
			}
		}
		// 选中
		:deep(.is-active) {
			color: #6F8378 !important;
			background: #EAF0EC !important;
			font-weight: 600 !important;
			border-radius: 10px !important;
			line-height: 63px !important;
		}
		
		// 悬浮
		:deep(.first_item:hover) {
			color: #6F8378 !important;
			background: #F3F2ED !important;
			font-weight: 600 !important;
			border-radius: 10px !important;
			line-height: 63px !important;
		}
	}
</style>
<style lang="scss">
	// 二级
	.menu_popper {
		border:none !important;
		background: none !important;

		// 二级总盒子
		.el-menu--popup {
			border: 1px solid #EAE8E1 !important;
			border-radius: 12px !important;
			padding: 8px !important;
			box-shadow: 0 12px 32px rgba(74, 79, 76, .12) !important;
		}

		// 二级菜单
		.menu_item_view {
			padding: 0 20px !important;
			color: #6E7571 !important;
			background: #fff !important;
			border-radius: 8px !important;
			line-height: 42px !important;
			height: 42px !important;
		}
		
		// 选中
		.is-active {
			padding: 0 20px !important;
			color: #6F8378 !important;
			background: #EAF0EC !important;
			border-radius: 8px !important;
			line-height: 42px !important;
			height: 42px !important;
		}
		
		// 悬浮
		.menu_item_view:hover {
			padding: 0 20px !important;
			color: #6F8378 !important;
			background: #F3F2ED !important;
			border-radius: 8px !important;
			line-height: 42px !important;
			height: 42px !important;
		}
	}
</style>