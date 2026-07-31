import { lazy } from "react";
import { RouteObject } from "react-router-dom";
import { system, user } from "../api";
import { getToken } from "../utils";
// 页面加载
import { InitPage } from "../pages/init";
import LoginPage from "../pages/login";
import WithFooter from "../pages/layouts/with-footer";
import WithoutFooter from "../pages/layouts/without-footer";

//用户中心页面
const MemberPage = lazy(() => import("../pages/member/index"));
//主页
const IndexPage = lazy(() => import("../pages/index/index"));
//修改密码页面
const ChangePasswordPage = lazy(() => import("../pages/change-password/index"));
//修改部门页面
const ChangeDepartmentPage = lazy(
  () => import("../pages/change-department/index")
);
//学习页面
const StudyPage = lazy(() => import("../pages/study/index"));
//课程页面
const CoursePage = lazy(() => import("../pages/course/index"));
const CoursePlayPage = lazy(() => import("../pages/course/video"));

import PrivateRoute from "../components/private-route";

const BootstrapFailurePage = () => (
  <main role="alert" style={{ padding: 24, textAlign: "center" }}>
    <h1>服务暂时不可用</h1>
    <p>系统正在恢复，请稍后重试。</p>
    <button type="button" onClick={() => window.location.reload()}>
      重试
    </button>
  </main>
);

const RootPage = lazy(async () => {
  try {
    const configRes: any = await system.config();
    let loginData: any;
    if (getToken()) {
      const userRes: any = await user.detail();
      loginData = userRes.data;
    }
    return {
      default: () => <InitPage configData={configRes.data} loginData={loginData} />,
    };
  } catch (e) {
    console.error("系统初始化失败", e);
    return { default: BootstrapFailurePage };
  }
});

const routes: RouteObject[] = [
  {
    path: "/",
    element: <RootPage />,
    children: [
      {
        path: "/",
        element: <WithFooter />,
        children: [
          {
            path: "/",
            element: <PrivateRoute Component={<IndexPage />} />,
          },
          {
            path: "/member",
            element: <PrivateRoute Component={<MemberPage />} />,
          },
          {
            path: "/study",
            element: <PrivateRoute Component={<StudyPage />} />,
          },
        ],
      },
      {
        path: "/",
        element: <WithoutFooter />,
        children: [
          {
            path: "/login",
            element: <LoginPage />,
          },
          {
            path: "/change-password",
            element: <PrivateRoute Component={<ChangePasswordPage />} />,
          },
          {
            path: "/change-department",
            element: <PrivateRoute Component={<ChangeDepartmentPage />} />,
          },
          {
            path: "/course/:courseId",
            element: <PrivateRoute Component={<CoursePage />} />,
          },
          {
            path: "/course/:courseId/hour/:hourId",
            element: <PrivateRoute Component={<CoursePlayPage />} />,
          },
        ],
      },
    ],
  },
];

export default routes;
