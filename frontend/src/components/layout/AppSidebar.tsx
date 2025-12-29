import { NavLink, useLocation } from "react-router-dom";
import {
  LayoutDashboard,
  Zap,
  BarChart3,
  LineChart,
  User,
  LogOut,
  Bell,
  AlertTriangle,
} from "lucide-react";
import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarGroupContent,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
} from "@/components/ui/sidebar";
import { useAuth } from "@/contexts/AuthContext";
import { cn } from "@/lib/utils";

const navItems = [
  { title: "DASHBOARD", url: "/", icon: LayoutDashboard },
  { title: "ACTIONS", url: "/actions", icon: Zap },
  { title: "METRICS", url: "/metrics", icon: BarChart3 },
  { title: "ANALYTICS", url: "/analytics", icon: LineChart },
  { title: "PROFILE", url: "/profile", icon: User },
];

export function AppSidebar() {
  const { user, logout } = useAuth();
  const location = useLocation();

  return (
    <Sidebar className="border-r border-sidebar-border">
      <SidebarHeader className="p-6 border-b border-sidebar-border">
        <div className="flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-lg gradient-primary glow-primary">
            <Bell className="h-5 w-5 text-primary-foreground" />
          </div>
          <div>
            <h1 className="text-lg font-bold text-sidebar-foreground tracking-tight uppercase">AlertHub</h1>
            <p className="text-xs text-sidebar-muted uppercase tracking-wider">Monitoring</p>
          </div>
        </div>
      </SidebarHeader>

      <SidebarContent className="px-3 py-4">
        <SidebarGroup>
          <SidebarGroupContent>
            <SidebarMenu className="space-y-1">
              {navItems.map((item) => {
                const isActive = location.pathname === item.url;
                return (
                  <SidebarMenuItem key={item.title}>
                    <SidebarMenuButton asChild>
                      <NavLink
                        to={item.url}
                        className={cn(
                          "flex items-center gap-3 rounded-lg px-4 py-3 text-sm font-medium transition-all",
                          isActive
                            ? "gradient-primary text-primary-foreground glow-border"
                            : "text-sidebar-muted hover:bg-sidebar-accent hover:text-sidebar-foreground"
                        )}
                      >
                        <item.icon className="h-4 w-4" />
                        <span className="tracking-wide">{item.title}</span>
                      </NavLink>
                    </SidebarMenuButton>
                  </SidebarMenuItem>
                );
              })}
            </SidebarMenu>
          </SidebarGroupContent>
        </SidebarGroup>

        {/* System Status */}
        <div className="mt-6 mx-1 p-4 rounded-lg bg-sidebar-accent border border-sidebar-border">
          <div className="flex items-center gap-2 mb-2">
            <AlertTriangle className="h-4 w-4 text-primary" />
            <span className="text-xs font-semibold text-sidebar-foreground uppercase tracking-wide">System Status</span>
          </div>
          <div className="flex items-center gap-2">
            <div className="h-2 w-2 rounded-full bg-success animate-pulse-soft" />
            <span className="text-xs text-sidebar-muted">All systems operational</span>
          </div>
        </div>
      </SidebarContent>

      <SidebarFooter className="p-4 border-t border-sidebar-border">
        <div className="flex items-center gap-3 px-2 py-2">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/20 text-primary text-sm font-bold uppercase">
            {user?.username?.charAt(0)}
          </div>
          <div className="flex-1 min-w-0">
            <p className="text-sm font-semibold text-sidebar-foreground truncate uppercase tracking-wide">
              {user?.username}
            </p>
            <p className="text-xs text-sidebar-muted truncate">
              {user?.roles.length} permission{user?.roles.length !== 1 ? "s" : ""}
            </p>
          </div>
          <button
            onClick={logout}
            className="p-2.5 rounded-lg text-sidebar-muted hover:text-primary hover:bg-sidebar-accent transition-colors"
            title="Logout"
          >
            <LogOut className="h-4 w-4" />
          </button>
        </div>
      </SidebarFooter>
    </Sidebar>
  );
}
