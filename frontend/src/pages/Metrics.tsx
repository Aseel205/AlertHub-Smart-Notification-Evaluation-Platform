import { useEffect, useState } from "react";
import { Plus, MoreHorizontal, Pencil, Trash2, Clock, Hash, BarChart3 } from "lucide-react";
import { DashboardLayout } from "@/components/layout/DashboardLayout";
import { DataTable } from "@/components/ui/data-table";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/components/ui/alert-dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Slider } from "@/components/ui/slider";
import { useAuth } from "@/contexts/AuthContext";
import {
  getMetrics,
  createMetric,
  updateMetric,
  deleteMetric,
  Metric,
  LABELS,
} from "@/lib/api";
import { useToast } from "@/hooks/use-toast";

export default function Metrics() {
  const { hasRole } = useAuth();
  const { toast } = useToast();
  const [metrics, setMetrics] = useState<Metric[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [isDeleteOpen, setIsDeleteOpen] = useState(false);
  const [selectedMetric, setSelectedMetric] = useState<Metric | null>(null);
  const [formData, setFormData] = useState({
    name: "",
    label: "bug",
    threshold: 5,
    timeFrameHours: 12,
  });

  useEffect(() => {
    loadMetrics();
  }, []);

  const loadMetrics = async () => {
    setIsLoading(true);
    try {
      const data = await getMetrics();
      setMetrics(data || []);
    } catch (error) {
      console.error("Failed to load metrics:", error);
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreate = () => {
    setSelectedMetric(null);
    setFormData({
      name: "",
      label: "bug",
      threshold: 5,
      timeFrameHours: 12,
    });
    setIsDialogOpen(true);
  };

  const handleEdit = (metric: Metric) => {
    setSelectedMetric(metric);
    setFormData({
      name: metric.name,
      label: metric.label,
      threshold: metric.threshold,
      timeFrameHours: metric.timeFrameHours,
    });
    setIsDialogOpen(true);
  };

  
  const handleSubmit = async () => {
    try {
      const payload = {
        name: formData.name,
        label: toApiLabel(formData.label), // ✅ IMPORTANT
        threshold: Number(formData.threshold),
        timeFrameHours: Number(formData.timeFrameHours),
      };
  
      if (selectedMetric) {
        await updateMetric(selectedMetric.id, payload);
        toast({ title: "Metric Updated", description: "Metric updated successfully." });
      } else {
        await createMetric(payload);
        toast({ title: "Metric Created", description: "Metric created successfully." });
      }
  
      setIsDialogOpen(false);
      loadMetrics();
    } catch {
      toast({
        title: "Error",
        description: "Failed to save metric.",
        variant: "destructive",
      });
    }
  };


  const handleDelete = async () => {
    if (!selectedMetric) return;
    try {
      await deleteMetric(selectedMetric.id);
      toast({ title: "Metric Deleted", description: "Metric has been deleted successfully." });
      setIsDeleteOpen(false);
      setSelectedMetric(null);
      loadMetrics();
    } catch (error) {
      toast({ title: "Error", description: "Failed to delete metric.", variant: "destructive" });
    }
  };


  const toApiLabel = (label: string): string => label.toUpperCase();


  const getLabelColor = (label: string) => {
    const colors: Record<string, string> = {
      bug: "bg-destructive/20 text-destructive border-destructive/30",
      documentation: "bg-primary/20 text-primary border-primary/30",
      duplicate: "bg-muted text-muted-foreground border-border",
      enhancement: "bg-success/20 text-success border-success/30",
      good_first_issue: "bg-success/20 text-success border-success/30",
      help_wanted: "bg-warning/20 text-warning border-warning/30",
      invalid: "bg-muted text-muted-foreground border-border",
      question: "bg-primary/20 text-primary border-primary/30",
      wontfix: "bg-muted text-muted-foreground border-border",
    };
    return colors[label] || colors.bug;
  };

  const columns = [
    {
      key: "name",
      header: "NAME",
      cell: (metric: Metric) => (
        <span className="font-semibold text-foreground">{metric.name}</span>
      ),
    },
    {
      key: "label",
      header: "LABEL",
      cell: (metric: Metric) => (
        <Badge variant="outline" className={getLabelColor(metric.label)}>
          {metric.label.replace(/_/g, " ").toUpperCase()}
        </Badge>
      ),
    },
    {
      key: "threshold",
      header: "THRESHOLD",
      cell: (metric: Metric) => (
        <div className="flex items-center gap-2 text-primary font-mono">
          <Hash className="h-4 w-4" />
          <span className="font-bold">≥ {metric.threshold}</span>
        </div>
      ),
    },
    {
      key: "timeframe",
      header: "TIME FRAME",
      cell: (metric: Metric) => (
        <div className="flex items-center gap-2 text-muted-foreground">
          <Clock className="h-4 w-4" />
          <span className="font-mono">{metric.timeFrameHours}h</span>
        </div>
      ),
    },
    {
      key: "actions",
      header: "",
      className: "w-12",
      cell: (metric: Metric) => (
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" size="icon" className="h-8 w-8">
              <MoreHorizontal className="h-4 w-4" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end" className="bg-card border-border">
            {hasRole("updateMetric") && (
              <DropdownMenuItem onClick={() => handleEdit(metric)} className="cursor-pointer">
                <Pencil className="h-4 w-4 mr-2" />
                Edit
              </DropdownMenuItem>
            )}
            {hasRole("deleteMetric") && (
              <>
                <DropdownMenuSeparator />
                <DropdownMenuItem
                  onClick={() => {
                    setSelectedMetric(metric);
                    setIsDeleteOpen(true);
                  }}
                  className="text-destructive focus:text-destructive cursor-pointer"
                >
                  <Trash2 className="h-4 w-4 mr-2" />
                  Delete
                </DropdownMenuItem>
              </>
            )}
          </DropdownMenuContent>
        </DropdownMenu>
      ),
    },
  ];

  return (
    <DashboardLayout
      title="Metrics"
      subtitle="Define conditions for triggering alerts"
      actions={
        hasRole("createMetric") && (
          <Button onClick={handleCreate} size="sm" className="gradient-primary hover:opacity-90">
            <Plus className="h-4 w-4 mr-2" />
            NEW METRIC
          </Button>
        )
      }
    >
      {/* Stats Header */}
      <div className="mb-6 p-4 rounded-lg bg-card border border-border flex items-center gap-6">
        <div className="flex items-center gap-3">
          <BarChart3 className="h-5 w-5 text-primary" />
          <div>
            <p className="text-2xl font-bold text-foreground">{metrics.length}</p>
            <p className="text-xs text-muted-foreground uppercase tracking-wide">Total Metrics</p>
          </div>
        </div>
        <div className="h-8 w-px bg-border" />
        <div>
          <p className="text-2xl font-bold text-primary">{metrics.filter(m => m.label === 'bug').length}</p>
          <p className="text-xs text-muted-foreground uppercase tracking-wide">Bug Trackers</p>
        </div>
      </div>

      <DataTable
        data={metrics}
        columns={columns}
        emptyMessage="No metrics configured yet"
        isLoading={isLoading}
      />

      {/* Create/Edit Dialog */}
      <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
        <DialogContent className="max-w-md bg-card border-border">
          <DialogHeader>
            <DialogTitle className="uppercase tracking-wide">{selectedMetric ? "Edit Metric" : "Create Metric"}</DialogTitle>
            <DialogDescription>
              {selectedMetric ? "Update the metric configuration" : "Define a new tracking metric"}
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-5 py-4">
            <div className="space-y-2">
              <Label htmlFor="name" className="uppercase text-xs tracking-wide">Name</Label>
              <Input
                id="name"
                value={formData.name}
                onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                placeholder="e.g., bug_10_12"
                className="bg-muted border-border"
              />
            </div>
            <div className="space-y-2">
              <Label className="uppercase text-xs tracking-wide">Label</Label>
              <Select
                value={formData.label}
                onValueChange={(value) => setFormData({ ...formData, label: value })}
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
            <div className="space-y-3">
              <div className="flex justify-between">
                <Label className="uppercase text-xs tracking-wide">Threshold</Label>
                <span className="text-sm font-mono text-primary">{formData.threshold} tasks</span>
              </div>
              <Slider
                value={[formData.threshold]}
                onValueChange={([value]) => setFormData({ ...formData, threshold: value })}
                min={1}
                max={50}
                step={1}
                className="[&_[role=slider]]:bg-primary"
              />
              <p className="text-xs text-muted-foreground">
                Alert when {formData.threshold} or more tasks match
              </p>
            </div>
            <div className="space-y-3">
              <div className="flex justify-between">
                <Label className="uppercase text-xs tracking-wide">Time Frame</Label>
                <span className="text-sm font-mono text-primary">{formData.timeFrameHours} hours</span>
              </div>
              <Slider
                value={[formData.timeFrameHours]}
                onValueChange={([value]) => setFormData({ ...formData, timeFrameHours: value })}
                min={1}
                max={24}
                step={1}
                className="[&_[role=slider]]:bg-primary"
              />
              <p className="text-xs text-muted-foreground">
                Check tasks within the last {formData.timeFrameHours} hour{formData.timeFrameHours > 1 ? "s" : ""}
              </p>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsDialogOpen(false)}>Cancel</Button>
            <Button onClick={handleSubmit} className="gradient-primary hover:opacity-90">
              {selectedMetric ? "Update" : "Create"}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Delete Confirmation */}
      <AlertDialog open={isDeleteOpen} onOpenChange={setIsDeleteOpen}>
        <AlertDialogContent className="bg-card border-border">
          <AlertDialogHeader>
            <AlertDialogTitle className="uppercase tracking-wide">Delete Metric</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{selectedMetric?.name}"? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="border-border">Cancel</AlertDialogCancel>
            <AlertDialogAction onClick={handleDelete} className="bg-destructive text-destructive-foreground hover:bg-destructive/90">
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </DashboardLayout>
  );
}
