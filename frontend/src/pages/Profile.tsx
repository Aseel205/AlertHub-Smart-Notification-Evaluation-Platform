import { useEffect, useState } from "react";
import { User, Mail, Phone, Shield, RefreshCw, Terminal } from "lucide-react";
import { DashboardLayout } from "@/components/layout/DashboardLayout";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { useAuth } from "@/contexts/AuthContext";
import { getMe } from "@/lib/api";
import { useToast } from "@/hooks/use-toast";

interface UserProfile {
  id: number;
  username: string;
  email: string;
  phone?: string;
}

export default function Profile() {
  const { user } = useAuth();
  const { toast } = useToast();
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    setIsLoading(true);
    try {
      const data = await getMe();
      setProfile(data);
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to load profile data.",
        variant: "destructive",
      });
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <DashboardLayout
      title="Profile"
      subtitle="View your account information"
      actions={
        <Button onClick={loadProfile} disabled={isLoading} variant="outline" size="sm">
          <RefreshCw className={`h-4 w-4 mr-2 ${isLoading ? "animate-spin" : ""}`} />
          REFRESH
        </Button>
      }
    >
      <div className="max-w-2xl space-y-6">
        {/* Profile Header */}
        <Card className="bg-card border-border overflow-hidden">
          <div className="h-24 gradient-primary relative">
            <div className="absolute inset-0 opacity-20">
              <div 
                className="absolute inset-0"
                style={{
                  backgroundImage: `linear-gradient(45deg, transparent 45%, hsl(var(--background)) 45%, hsl(var(--background)) 55%, transparent 55%)`,
                  backgroundSize: '20px 20px'
                }}
              />
            </div>
          </div>
          <CardContent className="-mt-12 relative">
            <div className="flex items-end gap-6">
              <div className="h-24 w-24 rounded-lg bg-card border-4 border-background flex items-center justify-center glow-primary">
                <span className="text-4xl font-bold text-primary">
                  {user?.username?.charAt(0).toUpperCase()}
                </span>
              </div>
              <div className="pb-2">
                <h2 className="text-2xl font-bold text-foreground uppercase tracking-wide">
                  {profile?.username || user?.username}
                </h2>
                <p className="text-muted-foreground text-sm">
                  {user?.roles.length} permission{user?.roles.length !== 1 ? "s" : ""} assigned
                </p>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* Contact Information */}
        <Card className="bg-card border-border">
          <CardHeader>
            <CardTitle className="uppercase tracking-wide text-sm flex items-center gap-2">
              <Terminal className="h-4 w-4 text-primary" />
              Contact Information
            </CardTitle>
            <CardDescription>Your account details from the system</CardDescription>
          </CardHeader>
          <CardContent className="space-y-3">
            {isLoading ? (
              <div className="space-y-3">
                {[...Array(3)].map((_, i) => (
                  <div key={i} className="h-14 rounded-lg bg-muted animate-pulse" />
                ))}
              </div>
            ) : (
              <>
                <div className="flex items-center gap-4 p-4 rounded-lg bg-muted/50 border border-border">
                  <User className="h-5 w-5 text-primary" />
                  <div>
                    <p className="text-xs text-muted-foreground uppercase tracking-wide">Username</p>
                    <p className="font-semibold text-foreground">{profile?.username}</p>
                  </div>
                </div>
                <div className="flex items-center gap-4 p-4 rounded-lg bg-muted/50 border border-border">
                  <Mail className="h-5 w-5 text-primary" />
                  <div>
                    <p className="text-xs text-muted-foreground uppercase tracking-wide">Email</p>
                    <p className="font-semibold text-foreground font-mono">{profile?.email || "Not set"}</p>
                  </div>
                </div>
                <div className="flex items-center gap-4 p-4 rounded-lg bg-muted/50 border border-border">
                  <Phone className="h-5 w-5 text-primary" />
                  <div>
                    <p className="text-xs text-muted-foreground uppercase tracking-wide">Phone</p>
                    <p className="font-semibold text-foreground font-mono">{profile?.phone || "Not set"}</p>
                  </div>
                </div>
              </>
            )}
          </CardContent>
        </Card>

        {/* Permissions */}
        <Card className="bg-card border-border">
          <CardHeader>
            <CardTitle className="flex items-center gap-2 uppercase tracking-wide text-sm">
              <Shield className="h-4 w-4 text-primary" />
              Permissions
            </CardTitle>
            <CardDescription>Your assigned roles and access rights</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="flex flex-wrap gap-2 mb-6">
              {user?.roles.map((role) => (
                <span
                  key={role}
                  className="inline-flex items-center px-3 py-1.5 rounded-md text-xs font-bold bg-primary/20 text-primary border border-primary/30 uppercase tracking-wide"
                >
                  {role}
                </span>
              ))}
            </div>
            <div className="p-4 rounded-lg bg-muted/50 border border-border">
              <h4 className="font-bold text-foreground mb-3 uppercase tracking-wide text-xs flex items-center gap-2">
                <Terminal className="h-3 w-3" />
                Permission Reference
              </h4>
              <ul className="text-sm text-muted-foreground space-y-2">
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">read</span>
                  <span>View actions and metrics</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">createAction</span>
                  <span>Create new actions</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">updateAction</span>
                  <span>Edit existing actions</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">deleteAction</span>
                  <span>Remove actions</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">createMetric</span>
                  <span>Create new metrics</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">updateMetric</span>
                  <span>Edit existing metrics</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">deleteMetric</span>
                  <span>Remove metrics</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">triggerScan</span>
                  <span>Manually trigger data scan</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">triggerProcess</span>
                  <span>Manually trigger action check</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-mono text-primary text-xs bg-primary/10 px-1.5 py-0.5 rounded">triggerEvaluation</span>
                  <span>Access analytics</span>
                </li>
              </ul>
            </div>
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}
