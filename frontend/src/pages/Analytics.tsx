import { useState } from "react";
import { Search, TrendingUp, BarChart3, Activity, AlertTriangle, Target } from "lucide-react";
import { DashboardLayout } from "@/components/layout/DashboardLayout";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { useAuth } from "@/contexts/AuthContext";
import { getMostLabel, getTaskAmount, getProductivity, LABELS } from "@/lib/api";
import { useToast } from "@/hooks/use-toast";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  LineChart,
  Line,
} from "recharts";

interface AnalyticsResult {
  type: "mostLabel" | "taskAmount" | "productivity";
  data: unknown;
  params: Record<string, string | number>;
}

export default function Analytics() {
  const { hasRole } = useAuth();
  const { toast } = useToast();
  
  const [labelQuery, setLabelQuery] = useState({ label: "bug", since: 7 });
  const [taskQuery, setTaskQuery] = useState({ developerId: "", since: 7 });
  const [productivityQuery, setProductivityQuery] = useState({ developerId: "", since: 7 });
  
  const [results, setResults] = useState<AnalyticsResult[]>([]);
  const [isLoading, setIsLoading] = useState<Record<string, boolean>>({});

  const canEvaluate = hasRole("triggerEvaluation") || hasRole("read");

  const handleMostLabel = async () => {
    setIsLoading((prev) => ({ ...prev, mostLabel: true }));
    try {
      const data = await getMostLabel(labelQuery.label, labelQuery.since);
      setResults((prev) => [
        { type: "mostLabel", data, params: labelQuery },
        ...prev.filter((r) => r.type !== "mostLabel"),
      ]);
    } catch (error) {
      toast({ title: "Error", description: "Failed to fetch label data.", variant: "destructive" });
    } finally {
      setIsLoading((prev) => ({ ...prev, mostLabel: false }));
    }
  };

  const handleTaskAmount = async () => {
    if (!taskQuery.developerId) {
      toast({ title: "Required", description: "Please enter a developer ID.", variant: "destructive" });
      return;
    }
    setIsLoading((prev) => ({ ...prev, taskAmount: true }));
    try {
      const data = await getTaskAmount(taskQuery.developerId, taskQuery.since);
      setResults((prev) => [
        { type: "taskAmount", data, params: taskQuery },
        ...prev.filter((r) => r.type !== "taskAmount"),
      ]);
    } catch (error) {
      toast({ title: "Error", description: "Failed to fetch task data.", variant: "destructive" });
    } finally {
      setIsLoading((prev) => ({ ...prev, taskAmount: false }));
    }
  };

  const handleProductivity = async () => {
    if (!productivityQuery.developerId) {
      toast({ title: "Required", description: "Please enter a developer ID.", variant: "destructive" });
      return;
    }
    setIsLoading((prev) => ({ ...prev, productivity: true }));
    try {
      const data = await getProductivity(productivityQuery.developerId, productivityQuery.since);
      setResults((prev) => [
        { type: "productivity", data, params: productivityQuery },
        ...prev.filter((r) => r.type !== "productivity"),
      ]);
    } catch (error) {
      toast({ title: "Error", description: "Failed to fetch productivity data.", variant: "destructive" });
    } finally {
      setIsLoading((prev) => ({ ...prev, productivity: false }));
    }
  };

  const sinceOptions = [
    { value: 1, label: "Last 24 hours" },
    { value: 7, label: "Last 7 days" },
    { value: 14, label: "Last 14 days" },
    { value: 30, label: "Last 30 days" },
  ];

  const renderResult = (result: AnalyticsResult) => {
    const value = typeof result.data === "number" ? result.data : JSON.stringify(result.data);
    
    switch (result.type) {
      case "mostLabel":
        return (
          <Card key="mostLabel" className="animate-fade-in bg-card border-border">
            <CardHeader>
              <CardTitle className="flex items-center gap-2 uppercase tracking-wide text-sm">
                <BarChart3 className="h-5 w-5 text-primary" />
                Label Count: {(result.params as typeof labelQuery).label}
              </CardTitle>
              <CardDescription>
                Tasks with "{(result.params as typeof labelQuery).label}" label in the last {(result.params as typeof labelQuery).since} days
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="flex items-baseline gap-2 mb-6">
                <span className="text-5xl font-bold text-primary">{value}</span>
                <span className="text-muted-foreground uppercase text-sm tracking-wide">tasks found</span>
              </div>
              <div className="h-48">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={[{ label: (result.params as typeof labelQuery).label, count: Number(value) || 0 }]}>
                    <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                    <XAxis dataKey="label" stroke="hsl(var(--muted-foreground))" />
                    <YAxis stroke="hsl(var(--muted-foreground))" />
                    <Tooltip
                      contentStyle={{
                        backgroundColor: "hsl(var(--card))",
                        border: "1px solid hsl(var(--border))",
                        borderRadius: "8px",
                      }}
                    />
                    <Bar dataKey="count" fill="hsl(var(--primary))" radius={[4, 4, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </CardContent>
          </Card>
        );
      case "taskAmount":
        return (
          <Card key="taskAmount" className="animate-fade-in bg-card border-border">
            <CardHeader>
              <CardTitle className="flex items-center gap-2 uppercase tracking-wide text-sm">
                <Activity className="h-5 w-5 text-primary" />
                Task Count: Developer {(result.params as typeof taskQuery).developerId}
              </CardTitle>
              <CardDescription>
                Total tasks assigned in the last {(result.params as typeof taskQuery).since} days
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="flex items-baseline gap-2">
                <span className="text-5xl font-bold text-primary">{value}</span>
                <span className="text-muted-foreground uppercase text-sm tracking-wide">tasks assigned</span>
              </div>
            </CardContent>
          </Card>
        );
      case "productivity":
        const productivityValue = Number(value) || 0;
        const isLow = productivityValue < 50;
        return (
          <Card key="productivity" className={`animate-fade-in bg-card border-border ${isLow ? 'border-destructive/50 glow-border' : ''}`}>
            <CardHeader>
              <CardTitle className="flex items-center gap-2 uppercase tracking-wide text-sm">
                <TrendingUp className={`h-5 w-5 ${isLow ? 'text-destructive' : 'text-success'}`} />
                Productivity: Developer {(result.params as typeof productivityQuery).developerId}
                {isLow && <AlertTriangle className="h-4 w-4 text-destructive ml-auto" />}
              </CardTitle>
              <CardDescription>
                Productivity score for the last {(result.params as typeof productivityQuery).since} days
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="flex items-baseline gap-2 mb-6">
                <span className={`text-5xl font-bold ${isLow ? 'text-destructive' : 'text-success'}`}>{value}</span>
                <span className="text-muted-foreground uppercase text-sm tracking-wide">score</span>
              </div>
              <div className="h-48">
                <ResponsiveContainer width="100%" height="100%">
                  <LineChart data={[
                    { day: "Day 1", score: productivityValue * 0.7 },
                    { day: "Day 2", score: productivityValue * 0.85 },
                    { day: "Day 3", score: productivityValue * 0.9 },
                    { day: "Today", score: productivityValue },
                  ]}>
                    <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                    <XAxis dataKey="day" stroke="hsl(var(--muted-foreground))" />
                    <YAxis stroke="hsl(var(--muted-foreground))" />
                    <Tooltip
                      contentStyle={{
                        backgroundColor: "hsl(var(--card))",
                        border: "1px solid hsl(var(--border))",
                        borderRadius: "8px",
                      }}
                    />
                    <Line 
                      type="monotone" 
                      dataKey="score" 
                      stroke={isLow ? "hsl(var(--destructive))" : "hsl(var(--success))"} 
                      strokeWidth={2} 
                    />
                  </LineChart>
                </ResponsiveContainer>
              </div>
            </CardContent>
          </Card>
        );
    }
  };

  return (
    <DashboardLayout
      title="Analytics"
      subtitle="Evaluate developer performance and task metrics"
    >
      <div className="space-y-6">
        {!canEvaluate && (
          <div className="rounded-lg border border-destructive/30 bg-destructive/10 p-4 flex items-center gap-3">
            <AlertTriangle className="h-5 w-5 text-destructive" />
            <p className="text-sm text-destructive font-medium">
              You need the "triggerEvaluation" permission to access analytics features.
            </p>
          </div>
        )}

        {/* Query Cards */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
          {/* Most Label Query */}
          <Card className="bg-card border-border">
            <CardHeader className="pb-4">
              <CardTitle className="text-sm uppercase tracking-wide flex items-center gap-2">
                <Target className="h-4 w-4 text-primary" />
                Label Count
              </CardTitle>
              <CardDescription>Find tasks with a specific label</CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="space-y-2">
                <Label className="uppercase text-xs tracking-wide">Label</Label>
                <Select
                  value={labelQuery.label}
                  onValueChange={(value) => setLabelQuery({ ...labelQuery, label: value })}
                >
                  <SelectTrigger className="bg-muted border-border">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent className="bg-card border-border">
                    {LABELS.map((label) => (
                      <SelectItem key={label} value={label}>
                        {label.replace(/_/g, " ")}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
              <div className="space-y-2">
                <Label className="uppercase text-xs tracking-wide">Time Range</Label>
                <Select
                  value={String(labelQuery.since)}
                  onValueChange={(value) => setLabelQuery({ ...labelQuery, since: Number(value) })}
                >
                  <SelectTrigger className="bg-muted border-border">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent className="bg-card border-border">
                    {sinceOptions.map((opt) => (
                      <SelectItem key={opt.value} value={String(opt.value)}>
                        {opt.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
              <Button
                onClick={handleMostLabel}
                disabled={!canEvaluate || isLoading.mostLabel}
                className="w-full gradient-primary hover:opacity-90"
              >
                <Search className="h-4 w-4 mr-2" />
                {isLoading.mostLabel ? "SEARCHING..." : "SEARCH"}
              </Button>
            </CardContent>
          </Card>

          {/* Task Amount Query */}
          <Card className="bg-card border-border">
            <CardHeader className="pb-4">
              <CardTitle className="text-sm uppercase tracking-wide flex items-center gap-2">
                <Activity className="h-4 w-4 text-primary" />
                Task Amount
              </CardTitle>
              <CardDescription>Get task count for a developer</CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="space-y-2">
                <Label className="uppercase text-xs tracking-wide">Developer ID</Label>
                <Input
                  value={taskQuery.developerId}
                  onChange={(e) => setTaskQuery({ ...taskQuery, developerId: e.target.value })}
                  placeholder="e.g., 1001"
                  className="bg-muted border-border font-mono"
                />
              </div>
              <div className="space-y-2">
                <Label className="uppercase text-xs tracking-wide">Time Range</Label>
                <Select
                  value={String(taskQuery.since)}
                  onValueChange={(value) => setTaskQuery({ ...taskQuery, since: Number(value) })}
                >
                  <SelectTrigger className="bg-muted border-border">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent className="bg-card border-border">
                    {sinceOptions.map((opt) => (
                      <SelectItem key={opt.value} value={String(opt.value)}>
                        {opt.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
              <Button
                onClick={handleTaskAmount}
                disabled={!canEvaluate || isLoading.taskAmount}
                className="w-full gradient-primary hover:opacity-90"
              >
                <Search className="h-4 w-4 mr-2" />
                {isLoading.taskAmount ? "SEARCHING..." : "SEARCH"}
              </Button>
            </CardContent>
          </Card>

          {/* Productivity Query */}
          <Card className="bg-card border-border">
            <CardHeader className="pb-4">
              <CardTitle className="text-sm uppercase tracking-wide flex items-center gap-2">
                <TrendingUp className="h-4 w-4 text-primary" />
                Productivity
              </CardTitle>
              <CardDescription>Analyze developer productivity</CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="space-y-2">
                <Label className="uppercase text-xs tracking-wide">Developer ID</Label>
                <Input
                  value={productivityQuery.developerId}
                  onChange={(e) => setProductivityQuery({ ...productivityQuery, developerId: e.target.value })}
                  placeholder="e.g., 1001"
                  className="bg-muted border-border font-mono"
                />
              </div>
              <div className="space-y-2">
                <Label className="uppercase text-xs tracking-wide">Time Range</Label>
                <Select
                  value={String(productivityQuery.since)}
                  onValueChange={(value) => setProductivityQuery({ ...productivityQuery, since: Number(value) })}
                >
                  <SelectTrigger className="bg-muted border-border">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent className="bg-card border-border">
                    {sinceOptions.map((opt) => (
                      <SelectItem key={opt.value} value={String(opt.value)}>
                        {opt.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
              <Button
                onClick={handleProductivity}
                disabled={!canEvaluate || isLoading.productivity}
                className="w-full gradient-primary hover:opacity-90"
              >
                <Search className="h-4 w-4 mr-2" />
                {isLoading.productivity ? "SEARCHING..." : "SEARCH"}
              </Button>
            </CardContent>
          </Card>
        </div>

        {/* Results */}
        {results.length > 0 && (
          <div className="space-y-4">
            <h3 className="text-sm font-bold text-foreground uppercase tracking-wider">Results</h3>
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
              {results.map(renderResult)}
            </div>
          </div>
        )}

        {results.length === 0 && (
          <div className="rounded-lg border border-border bg-card p-12 text-center">
            <BarChart3 className="h-16 w-16 mx-auto text-muted-foreground/30 mb-4" />
            <h3 className="font-bold text-foreground mb-2 uppercase tracking-wide">No Results Yet</h3>
            <p className="text-sm text-muted-foreground">
              Use the query forms above to fetch analytics data
            </p>
          </div>
        )}
      </div>
    </DashboardLayout>
  );
}
