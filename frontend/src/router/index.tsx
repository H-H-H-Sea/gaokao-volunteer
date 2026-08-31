import { Navigate } from 'react-router-dom'
import type { RouteObject } from 'react-router-dom'
import MainLayout from '@/layouts/MainLayout'
import Home from '@/pages/Home'
import Recommendation from '@/pages/Recommendation'
import RecommendResult from '@/pages/RecommendResult'
import UniversityList from '@/pages/UniversityList'
import UniversityDetail from '@/pages/UniversityDetail'
import MajorList from '@/pages/MajorList'
import MajorDetail from '@/pages/MajorDetail'
import UniversityCompare from '@/pages/UniversityCompare'
import MyPlan from '@/pages/MyPlan'
import Favorites from '@/pages/Favorites'
import MajorRecommendation from '@/pages/MajorRecommendation'
import History from '@/pages/History'
import Login from '@/pages/auth/Login'
import Register from '@/pages/auth/Register'

const routes: RouteObject[] = [
  { path: '/login', element: <Login /> },
  { path: '/register', element: <Register /> },
  {
    path: '/',
    element: <MainLayout />,
    children: [
      { index: true, element: <Home /> },
      { path: 'recommend', element: <Recommendation /> },
      { path: 'recommend/result', element: <RecommendResult /> },
      { path: 'universities', element: <UniversityList /> },
      { path: 'universities/:id', element: <UniversityDetail /> },
      { path: 'majors', element: <MajorList /> },
      { path: 'majors/:id', element: <MajorDetail /> },
      { path: 'compare', element: <UniversityCompare /> },
      { path: 'plan', element: <MyPlan /> },
      { path: 'favorites', element: <Favorites /> },
      { path: 'major-recommend', element: <MajorRecommendation /> },
      { path: 'history', element: <History /> },
    ],
  },
  { path: '*', element: <Navigate to="/" replace /> },
]

export default routes
