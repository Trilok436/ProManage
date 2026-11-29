import {
  CheckCircle,
  FolderKanban,
  FolderOpen,
  MoonIcon,
  ShieldCheck,
  SunIcon,
  Users,
} from "lucide-react";
import { useDispatch, useSelector } from "react-redux";
import { toggleTheme } from "../features/themeSlice";

const AuthLayout = ({ title, subtitle, children }) => {
  const dispatch = useDispatch();
  const { theme } = useSelector((state) => state.theme);

  return (
    <div className="min-h-screen flex flex-col lg:flex-row bg-white dark:bg-zinc-950 text-zinc-900 dark:text-zinc-100">
      {/* Left Showcase Panel (matches ProManage dashboard aesthetic) */}
      <div className="hidden lg:flex lg:w-1/2 relative overflow-hidden flex-col justify-between p-12 border-r border-zinc-200 dark:border-zinc-800 bg-zinc-50 dark:bg-zinc-950">
        <div className="pointer-events-none absolute -top-24 -left-24 size-96 rounded-full bg-blue-500/10 blur-3xl" />
        <div className="pointer-events-none absolute -bottom-24 -right-24 size-96 rounded-full bg-purple-500/10 blur-3xl" />

        {/* Brand Header */}
        <div className="relative z-10 flex items-center gap-3">
          <div className="size-10 rounded-xl bg-gradient-to-br from-blue-500 to-blue-600 flex items-center justify-center text-white shadow-sm">
            <FolderKanban className="size-5" />
          </div>
          <div>
            <span className="text-xl font-bold tracking-tight text-zinc-900 dark:text-white">
              ProManage
            </span>
            <p className="text-xs text-zinc-500 dark:text-zinc-400">
              Project & Workspace Suite
            </p>
          </div>
        </div>

        {/* Center Preview Cards */}
        <div className="relative z-10 my-auto max-w-lg space-y-6">
          <div>
            <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-md text-xs font-medium bg-blue-500/10 text-blue-600 dark:text-blue-400 border border-blue-500/20 mb-4">
              <ShieldCheck className="size-3.5" />
              Role-Based Workspace Security
            </span>
            <h2 className="text-3xl font-semibold leading-tight text-zinc-900 dark:text-white">
              Plan projects, assign tasks, and ship together.
            </h2>
            <p className="text-sm text-zinc-600 dark:text-zinc-400 mt-2">
              Keep your workspaces, sprints, analytics, and team discussions
              organized in one fast, focused place.
            </p>
          </div>

          {/* Mini Stats Grid Preview */}
          <div className="grid grid-cols-2 gap-4">
            <div className="bg-white dark:bg-gradient-to-br dark:from-zinc-800/70 dark:to-zinc-900/50 border border-zinc-200 dark:border-zinc-800 rounded-lg p-4">
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-xs text-zinc-500 dark:text-zinc-400">
                    Active Projects
                  </p>
                  <p className="text-2xl font-bold text-zinc-900 dark:text-white mt-0.5">
                    12
                  </p>
                  <p className="text-[11px] text-zinc-400 dark:text-zinc-500 mt-0.5">
                    across 3 workspaces
                  </p>
                </div>
                <div className="p-2.5 rounded-xl bg-blue-500/10">
                  <FolderOpen className="size-4 text-blue-500" />
                </div>
              </div>
            </div>

            <div className="bg-white dark:bg-gradient-to-br dark:from-zinc-800/70 dark:to-zinc-900/50 border border-zinc-200 dark:border-zinc-800 rounded-lg p-4">
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-xs text-zinc-500 dark:text-zinc-400">
                    Completed Tasks
                  </p>
                  <p className="text-2xl font-bold text-zinc-900 dark:text-white mt-0.5">
                    94%
                  </p>
                  <p className="text-[11px] text-zinc-400 dark:text-zinc-500 mt-0.5">
                    on-time delivery
                  </p>
                </div>
                <div className="p-2.5 rounded-xl bg-emerald-500/10">
                  <CheckCircle className="size-4 text-emerald-500" />
                </div>
              </div>
            </div>
          </div>

          {/* Mini Project Card Preview */}
          <div className="bg-white dark:bg-gradient-to-br dark:from-zinc-800/70 dark:to-zinc-900/50 border border-zinc-200 dark:border-zinc-800 rounded-lg p-5">
            <div className="flex items-start justify-between mb-3">
              <div>
                <h3 className="text-sm font-semibold text-zinc-900 dark:text-zinc-100">
                  LaunchPad Platform Release
                </h3>
                <p className="text-xs text-zinc-500 dark:text-zinc-400 mt-0.5">
                  Sprint tracking, team permissions &amp; calendar milestones
                </p>
              </div>
              <span className="text-xs px-2 py-0.5 rounded bg-emerald-200 text-emerald-900 dark:bg-emerald-500/20 dark:text-emerald-400 font-medium">
                Active
              </span>
            </div>
            <div className="space-y-1.5">
              <div className="flex items-center justify-between text-xs">
                <span className="text-zinc-500 dark:text-zinc-400">Progress</span>
                <span className="text-zinc-700 dark:text-zinc-300 font-medium">
                  75%
                </span>
              </div>
              <div className="w-full bg-zinc-200 dark:bg-zinc-800 rounded h-1.5">
                <div className="h-1.5 bg-blue-500 rounded w-3/4" />
              </div>
            </div>
            <div className="flex items-center justify-between mt-4 pt-3 border-t border-zinc-200 dark:border-zinc-800 text-xs text-zinc-500 dark:text-zinc-400">
              <span className="flex items-center gap-1.5">
                <Users className="size-3.5 text-purple-500" />
                Admin &amp; Member roles
              </span>
              <span className="px-2 py-0.5 rounded bg-zinc-100 dark:bg-zinc-800 text-zinc-700 dark:text-zinc-300">
                High Priority
              </span>
            </div>
          </div>
        </div>

        {/* Footer */}
        <p className="relative z-10 text-xs text-zinc-500 dark:text-zinc-500">
          Built for focused engineering and product teams.
        </p>
      </div>

      {/* Right Auth Form Panel */}
      <div className="flex-1 flex flex-col justify-between p-6 sm:p-10 relative">
        {/* Top bar with mobile brand + theme toggle */}
        <div className="flex items-center justify-between max-w-md w-full mx-auto lg:max-w-none">
          <div className="flex lg:hidden items-center gap-2.5">
            <div className="size-8 rounded-lg bg-gradient-to-br from-blue-500 to-blue-600 flex items-center justify-center text-white">
              <FolderKanban className="size-4" />
            </div>
            <span className="font-bold text-lg text-zinc-900 dark:text-white">
              ProManage
            </span>
          </div>

          <button
            type="button"
            onClick={() => dispatch(toggleTheme())}
            className="ml-auto size-9 flex items-center justify-center bg-white dark:bg-zinc-900 border border-zinc-200 dark:border-zinc-800 shadow-sm rounded-lg transition hover:scale-105 active:scale-95"
            title="Toggle theme"
          >
            {theme === "light" ? (
              <MoonIcon className="size-4 text-zinc-800" />
            ) : (
              <SunIcon className="size-4 text-yellow-400" />
            )}
          </button>
        </div>

        {/* Form Card */}
        <div className="w-full max-w-md mx-auto my-auto py-8">
          <div className="bg-white dark:bg-zinc-950 dark:bg-gradient-to-br dark:from-zinc-800/70 dark:to-zinc-900/50 border border-zinc-200 dark:border-zinc-800 rounded-xl shadow-sm p-7 sm:p-8">
            <div className="mb-6">
              <h1 className="text-2xl font-semibold text-zinc-900 dark:text-white">
                {title}
              </h1>
              {subtitle && (
                <p className="text-sm text-zinc-500 dark:text-zinc-400 mt-1">
                  {subtitle}
                </p>
              )}
            </div>
            {children}
          </div>
        </div>

        <div className="h-4" />
      </div>
    </div>
  );
};

export default AuthLayout;
