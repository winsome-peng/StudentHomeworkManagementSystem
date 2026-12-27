const config = {
    get() {
        return {
            url : process.env.VUE_APP_BASE_API_URL + process.env.VUE_APP_BASE_API + '/',
            name: process.env.VUE_APP_BASE_API,
			menuList:[
				{
					name: '作业信息管理',
					icon: '${frontMenu.fontClass}',
					child:[
						{
							name:'作业',
							url:'/index/zuoyeList'
						},
					]
				},
				// 学生成绩查询入口
				{
					name: '我的成绩',
					child: [
						{
							name: '成绩查询',
							url: '/index/zuoyepigaiList'
						}
					]
				},
			]
        }
    },
    getProjectName(){
        return {
            projectName: "基于web的学生作业管理系统"
        } 
    }
}
export default config
