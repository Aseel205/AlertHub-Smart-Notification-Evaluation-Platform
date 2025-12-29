import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Bell, LogIn, AlertCircle, Shield, Activity, Zap } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { useAuth } from "@/contexts/AuthContext";
import { useToast } from "@/hooks/use-toast";

export default function Login() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");
  
  const { login } = useAuth();
  const navigate = useNavigate();
  const { toast } = useToast();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");
    setIsLoading(true);

    try {
      await login(username, password);
      toast({
        title: "Access Granted",
        description: "Welcome to the monitoring system.",
      });
      navigate("/");
    } catch (err: unknown) {
      const errorMessage = err instanceof Error ? err.message : "Authentication failed";
      setError(errorMessage);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex bg-background">
      {/* Left side - Branding */}
      <div className="hidden lg:flex lg:w-1/2 gradient-dark p-12 flex-col justify-between relative overflow-hidden">
        {/* Background effects */}
        <div className="absolute inset-0">
          <div className="absolute top-1/4 left-1/4 w-96 h-96 bg-primary/20 rounded-full blur-[120px]" />
          <div className="absolute bottom-1/4 right-1/4 w-80 h-80 bg-primary/10 rounded-full blur-[100px]" />
          {/* Grid pattern */}
          <div 
            className="absolute inset-0 opacity-[0.03]"
            style={{
              backgroundImage: `linear-gradient(hsl(var(--foreground)) 1px, transparent 1px),
                               linear-gradient(90deg, hsl(var(--foreground)) 1px, transparent 1px)`,
              backgroundSize: '50px 50px'
            }}
          />
        </div>
        
        <div className="relative z-10">
          <div className="flex items-center gap-3">
            <div className="flex h-14 w-14 items-center justify-center rounded-xl gradient-primary glow-primary">
              <Bell className="h-7 w-7 text-primary-foreground" />
            </div>
            <span className="text-3xl font-bold text-foreground tracking-tight">ALERTHUB</span>
          </div>
        </div>

        <div className="relative z-10 space-y-8">
          <div>
            <h1 className="hero-title text-foreground leading-none mb-4">
              REAL-TIME<br />
              <span className="text-gradient">MONITORING</span><br />
              & ACTION ENGINE
            </h1>
            <p className="text-lg text-muted-foreground max-w-md">
              Enterprise-grade monitoring system for tracking task changes across Jira, GitHub, and ClickUp.
            </p>
          </div>

          {/* Feature highlights */}
          <div className="grid grid-cols-3 gap-4 max-w-md">
            <div className="flex flex-col items-center gap-2 p-4 rounded-lg bg-card/50 border border-border/50">
              <Shield className="h-6 w-6 text-primary" />
              <span className="text-xs text-muted-foreground text-center">Secure Auth</span>
            </div>
            <div className="flex flex-col items-center gap-2 p-4 rounded-lg bg-card/50 border border-border/50">
              <Activity className="h-6 w-6 text-primary" />
              <span className="text-xs text-muted-foreground text-center">Live Metrics</span>
            </div>
            <div className="flex flex-col items-center gap-2 p-4 rounded-lg bg-card/50 border border-border/50">
              <Zap className="h-6 w-6 text-primary" />
              <span className="text-xs text-muted-foreground text-center">Instant Alerts</span>
            </div>
          </div>
        </div>

        <div className="relative z-10">
          <p className="text-sm text-muted-foreground">
            © 2024 AlertHub • Spring Boot Microservices Architecture
          </p>
        </div>
      </div>

      {/* Right side - Login Form */}
      <div className="flex-1 flex items-center justify-center p-8">
        <div className="w-full max-w-md space-y-8 animate-fade-in">
          <div className="lg:hidden flex items-center justify-center gap-3 mb-8">
            <div className="flex h-12 w-12 items-center justify-center rounded-xl gradient-primary glow-primary">
              <Bell className="h-6 w-6 text-primary-foreground" />
            </div>
            <span className="text-2xl font-bold uppercase tracking-tight">AlertHub</span>
          </div>

          <div className="text-center lg:text-left">
            <h2 className="text-2xl font-bold text-foreground uppercase tracking-wide">System Access</h2>
            <p className="mt-2 text-muted-foreground">
              Enter your credentials to access the monitoring dashboard
            </p>
          </div>

          {error && (
            <div className="flex items-center gap-2 p-4 rounded-lg bg-destructive/10 border border-destructive/30 text-destructive">
              <AlertCircle className="h-5 w-5 flex-shrink-0" />
              <span className="text-sm font-medium">{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-5">
            <div className="space-y-2">
              <Label htmlFor="username" className="text-sm font-medium uppercase tracking-wide">Username</Label>
              <Input
                id="username"
                type="text"
                placeholder="Enter your username"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
                className="h-12 bg-card border-border focus:border-primary focus:ring-primary"
                autoComplete="username"
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="password" className="text-sm font-medium uppercase tracking-wide">Password</Label>
              <Input
                id="password"
                type="password"
                placeholder="Enter your password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                className="h-12 bg-card border-border focus:border-primary focus:ring-primary"
                autoComplete="current-password"
              />
            </div>

            <Button 
              type="submit" 
              className="w-full h-12 text-base font-semibold uppercase tracking-wide gradient-primary hover:opacity-90 transition-opacity"
              disabled={isLoading}
            >
              {isLoading ? (
                <div className="h-5 w-5 animate-spin rounded-full border-2 border-primary-foreground border-t-transparent" />
              ) : (
                <>
                  <LogIn className="h-5 w-5 mr-2" />
                  Authenticate
                </>
              )}
            </Button>
          </form>

          <div className="p-4 rounded-lg bg-card border border-border">
            <p className="text-center text-sm text-muted-foreground">
              Demo credentials: <code className="px-2 py-1 rounded bg-muted text-foreground font-mono text-xs">admin / admin1234</code>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
