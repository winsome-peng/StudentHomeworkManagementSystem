<template>
	<div class="dashboard">
		<div class="welcome_card">
			<div class="welcome_left">
				<div class="welcome_title">欢迎使用 {{ projectName }}</div>
				<div class="welcome_sub">{{ roleName }} · {{ today }} · 祝您使用愉快</div>
			</div>
			<div class="welcome_tag">数据概览</div>
		</div>

		<!-- 统计卡片：点击跳转对应管理页 -->
		<div class="stat_list">
			<div class="stat_card" v-for="item in statList" :key="item.key" @click="goPage(item.path)">
				<div class="stat_icon" :class="item.color">
					<el-icon>
						<component :is="item.icon" />
					</el-icon>
				</div>
				<div class="stat_info">
					<div class="stat_num">{{ item.value }}</div>
					<div class="stat_label">{{ item.label }}</div>
				</div>
			</div>
		</div>

		<div class="panel_row">
			<!-- 最新作业 -->
			<div class="panel">
				<div class="panel_head">
					<span class="panel_title">最新作业</span>
					<span class="panel_more" @click="goPage('/zuoye')">
						全部
						<el-icon><ArrowRight /></el-icon>
					</span>
				</div>
				<div class="panel_body">
					<div class="panel_row_item" v-for="(item,index) in zuoyeList" :key="item.id" @click="goPage('/zuoye')">
						<span class="item_index">{{ index + 1 }}</span>
						<span class="item_name">{{ item.zuoyemingcheng }}</span>
						<span class="item_tag" :class="isEnd(item) ? 'tag_end' : 'tag_doing'">
							{{ isEnd(item) ? '已截止' : '进行中' }}
						</span>
						<span class="item_time">{{ formatDate(item.jiezhi) }}</span>
					</div>
					<div class="panel_empty" v-if="zuoyeList.length === 0">暂无数据</div>
				</div>
			</div>

			<!-- 最近提交 -->
			<div class="panel">
				<div class="panel_head">
					<span class="panel_title">最近提交</span>
					<span class="panel_more" @click="goPage('/tijiaozuoye')">
						全部
						<el-icon><ArrowRight /></el-icon>
					</span>
				</div>
				<div class="panel_body">
					<div class="panel_item" v-for="item in tijiaoList" :key="item.id" @click="goPage('/tijiaozuoye')">
						<div class="item_main">
							<div class="item_name">
								{{ item.xingming }}
								<span class="item_code">{{ item.xuehao }}</span>
							</div>
							<div class="item_sub">{{ item.zuoyemingcheng }} · {{ formatDate(item.tijiaoshijian) }}</div>
						</div>
						<span class="item_tag tag_doing">{{ item.zhuangtai || '已提交' }}</span>
					</div>
					<div class="panel_empty" v-if="tijiaoList.length === 0">暂无数据</div>
				</div>
			</div>
		</div>
	</div>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance
	} from 'vue';
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	const projectName = context.$project.projectName
	// 当前登录身份与日期
	const roleName = context?.$toolUtil.storageGet('role') || '管理员'
	const today = context?.$toolUtil.getCurDate()

	// 统计卡片配置
	const statList = ref([
		{ key: 'xuesheng', label: '在册学生', value: 0, icon: 'User', path: '/xuesheng', color: 'c1' },
		{ key: 'jiaoshi', label: '任课教师', value: 0, icon: 'Avatar', path: '/jiaoshi', color: 'c2' },
		{ key: 'zuoye', label: '作业总数', value: 0, icon: 'Document', path: '/zuoye', color: 'c3' },
		{ key: 'tijiaozuoye', label: '提交记录', value: 0, icon: 'Upload', path: '/tijiaozuoye', color: 'c4' },
		{ key: 'zuoyepigai', label: '批改记录', value: 0, icon: 'EditPen', path: '/zuoyepigai', color: 'c5' },
	])
	// 最新作业 / 最近提交
	const zuoyeList = ref([])
	const tijiaoList = ref([])

	// 统计各模块总数（limit=1 只取 total）
	const loadCount = () => {
		statList.value.forEach(item => {
			context?.$http({
				url: `${item.key}/page`,
				method: 'get',
				params: { page: 1, limit: 1 }
			}).then(res => {
				item.value = Number(res.data.data.total)
			}).catch(() => {})
		})
	}
	// 最新作业
	const loadZuoye = () => {
		context?.$http({
			url: 'zuoye/page',
			method: 'get',
			params: { page: 1, limit: 5, sort: 'id', order: 'desc' }
		}).then(res => {
			zuoyeList.value = res.data.data.list
		}).catch(() => {})
	}
	// 最近提交
	const loadTijiao = () => {
		context?.$http({
			url: 'tijiaozuoye/page',
			method: 'get',
			params: { page: 1, limit: 5, sort: 'id', order: 'desc' }
		}).then(res => {
			tijiaoList.value = res.data.data.list
		}).catch(() => {})
	}
	// 时间只显示到分钟
	const formatDate = (val) => {
		if (!val) return '不限'
		return String(val).substring(0, 16)
	}
	// 按截止时间判断状态
	const isEnd = (item) => {
		if (!item.jiezhi) return false
		return String(item.jiezhi) < context?.$toolUtil.getCurDateTime()
	}
	// 跳转
	const goPage = (path) => {
		context?.$router.push(path)
	}

	const init = () => {
		loadCount()
		loadZuoye()
		loadTijiao()
	}
	init()
</script>

<style lang="scss" scoped>
	.dashboard {
		padding: 0 10px 20px;
	}
	// 欢迎条
	.welcome_card {
		padding: 24px 28px;
		margin: 0 0 18px;
		border-radius: 16px;
		border: 1px solid #DCE5DF;
		background: linear-gradient(135deg, #EAF0EC 0%, #DCE5DF 100%);
		display: flex;
		justify-content: space-between;
		align-items: center;
		.welcome_title {
			color: #4A4F4C;
			font-size: 20px;
			font-weight: 600;
			letter-spacing: .5px;
		}
		.welcome_sub {
			margin-top: 8px;
			color: #7A827D;
			font-size: 13px;
		}
		.welcome_tag {
			padding: 6px 16px;
			border-radius: 8px;
			background: #8B9E92;
			color: #fff;
			font-size: 13px;
			letter-spacing: 1px;
		}
	}
	// 统计卡片
	.stat_list {
		margin: 0 0 18px;
		display: grid;
		grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
		gap: 14px;
		.stat_card {
			cursor: pointer;
			padding: 18px;
			border-radius: 14px;
			border: 1px solid #EAE8E1;
			background: #FAF9F6;
			display: flex;
			align-items: center;
			gap: 14px;
			transition: all .2s ease;
		}
		.stat_card:hover {
			transform: translateY(-2px);
			border-color: #C3D0C7;
			box-shadow: 0 10px 24px rgba(74, 79, 76, .08);
		}
		.stat_icon {
			width: 44px;
			height: 44px;
			border-radius: 12px;
			display: flex;
			justify-content: center;
			align-items: center;
			font-size: 20px;
		}
		// 五种低饱和图标底色
		.c1 { background: #EAF0EC; color: #6F8378; }
		.c2 { background: #F3F6F3; color: #8B9E92; }
		.c3 { background: #EFF0EA; color: #8A9179; }
		.c4 { background: #FAF3F2; color: #B97A75; }
		.c5 { background: #F5EFEA; color: #C7A98F; }
		.stat_num {
			color: #4A4F4C;
			font-size: 24px;
			font-weight: 600;
			line-height: 1.2;
		}
		.stat_label {
			color: #7A827D;
			font-size: 13px;
		}
	}
	// 双栏面板
	.panel_row {
		display: grid;
		grid-template-columns: repeat(auto-fit, minmax(420px, 1fr));
		gap: 14px;
	}
	.panel {
		border-radius: 16px;
		border: 1px solid #EAE8E1;
		background: #FAF9F6;
		overflow: hidden;
		.panel_head {
			padding: 18px 20px 12px;
			display: flex;
			justify-content: space-between;
			align-items: center;
			.panel_title {
				position: relative;
				padding-left: 10px;
				color: #4A4F4C;
				font-size: 15px;
				font-weight: 600;
				&::before {
					content: '';
					position: absolute;
					left: 0;
					top: 3px;
					width: 3px;
					height: 14px;
					border-radius: 2px;
					background: #8B9E92;
				}
			}
			.panel_more {
				cursor: pointer;
				display: flex;
				align-items: center;
				gap: 2px;
				color: #8B9E92;
				font-size: 13px;
			}
			.panel_more:hover {
				color: #6F8378;
			}
		}
		.panel_body {
			padding: 0 12px 12px;
		}
	}
	// 作业条目
	.panel_row_item {
		cursor: pointer;
		padding: 12px 10px;
		border-top: 1px solid #F1F0EC;
		border-radius: 10px;
		display: flex;
		align-items: center;
		gap: 10px;
		transition: background .2s ease;
		.item_index {
			flex: 0 0 22px;
			width: 22px;
			height: 22px;
			border-radius: 7px;
			background: #EAF0EC;
			color: #6F8378;
			font-size: 12px;
			display: flex;
			justify-content: center;
			align-items: center;
		}
		.item_name {
			flex: 1;
			min-width: 0;
			color: #4A4F4C;
			font-size: 14px;
			overflow: hidden;
			white-space: nowrap;
			text-overflow: ellipsis;
		}
		.item_time {
			flex: 0 0 auto;
			color: #7A827D;
			font-size: 12px;
		}
	}
	// 提交条目
	.panel_item {
		cursor: pointer;
		padding: 12px 10px;
		border-top: 1px solid #F1F0EC;
		border-radius: 10px;
		display: flex;
		align-items: center;
		gap: 10px;
		transition: background .2s ease;
		.item_main {
			flex: 1;
			min-width: 0;
			.item_name {
				color: #4A4F4C;
				font-size: 14px;
				.item_code {
					margin-left: 6px;
					color: #A5ABA7;
					font-size: 12px;
				}
			}
			.item_sub {
				margin-top: 4px;
				color: #7A827D;
				font-size: 12px;
				overflow: hidden;
				white-space: nowrap;
				text-overflow: ellipsis;
			}
		}
	}
	.panel_row_item:first-child,
	.panel_item:first-child {
		border-top: 0;
	}
	.panel_row_item:hover,
	.panel_item:hover {
		background: #F3F6F3;
	}
	// 状态标签
	.item_tag {
		flex: 0 0 auto;
		padding: 0 8px;
		border-radius: 6px;
		font-size: 12px;
		line-height: 20px;
	}
	.tag_doing {
		background: #EAF0EC;
		color: #6F8378;
	}
	.tag_end {
		background: #F5E7E6;
		color: #B97A75;
	}
	// 空状态
	.panel_empty {
		padding: 40px 0;
		color: #A5ABA7;
		font-size: 13px;
		text-align: center;
	}
</style>
