import { useEffect, useState } from "react";
import { Plus, Mail, MessageSquare, MoreHorizontal, Pencil, Trash2, Power, PowerOff, Zap } from "lucide-react";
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
import { Textarea } from "@/components/ui/textarea";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { useAuth } from "@/contexts/AuthContext";
import {
  getActions,
  getAction,
  createAction,
  updateAction,
  deleteAction,
  enableAction,
  disableAction,
  getMetrics,
  Action,
  Metric,
  DAYS,
} from "@/lib/api";
import { useToast } from "@/hooks/use-toast";

export default function Actions() {
  const { hasRole } = useAuth();
  const { toast } = useToast();
  const [actions, setActions] = useState<Action[]>([]);
  const [metrics, setMetrics] = useState<Metric[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [isDeleteOpen, setIsDeleteOpen] = useState(false);
  const [selectedAction, setSelectedAction] = useState<Action | null>(null);
  const [formData, setFormData] = useState({
    name: "",
    actionType: "email" as "email" | "sms",
    to: "",
    runOnTime: "09:00",
    runOnDay: "All",
    message: "",
    conditionMetrics: [] as string[],
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setIsLoading(true);
    try {
      const [actionsData, metricsData] = await Promise.all([
        getActions(),
        getMetrics(),
      ]);
      setActions(actionsData || []);
      setMetrics(metricsData || []);
    } catch (error) {
      console.error("Failed to load data:", error);
    } finally {
      setIsLoading(false);
    }
  };

  const handleCreate = () => {
    setSelectedAction(null);
    setFormData({
      name: "",
      actionType: "email",
      to: "",
      runOnTime: "09:00",
      runOnDay: "All",
      message: "",
      conditionMetrics: [],
    });
    setIsDialogOpen(true);
  };

  const handleEdit = async (action: Action) => {
    try {
      const fullAction = await getAction(action.id);
  
      setSelectedAction(fullAction);
      setFormData({
        name: fullAction.name ?? "",
        actionType: fullAction.actionType,
        to: fullAction.to ?? "",              // ✅ FIX
        runOnTime: fullAction.runOnTime ?? "09:00",
        runOnDay: fullAction.runOnDay ?? "All",
        message: fullAction.message ?? "",
        conditionMetrics: fullAction.condition?.flat().map(String) ?? [],
      });
  
      setIsDialogOpen(true);
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to load action details.",
        variant: "destructive",
      });
    }
  };

  const handleSubmit = async () => {
    try {
      if (selectedAction) {
        // ✅ UPDATE payload (NO isEnabled)
        const updatePayload = {
          name: formData.name,
          actionType: toApiActionType(formData.actionType), // ✅ FIX
          to: formData.to,
          runOnTime: formData.runOnTime,
          runOnDay: formData.runOnDay,
          message: formData.message,
          condition: formData.conditionMetrics.length > 0
            ? [formData.conditionMetrics.map(Number)]
            : [[1]],
          isEnabled: selectedAction.isEnabled,
        };
        
        await updateAction(selectedAction.id, updatePayload);
        toast({ title: "Action Updated", description: "Action updated successfully." });
  
      } else {
        // ✅ CREATE payload (WITH isEnabled)
        const createPayload = {
          name: formData.name,
          actionType: toApiActionType(formData.actionType), // ✅ FIX
          to: formData.to,
          runOnTime: formData.runOnTime,
          runOnDay: formData.runOnDay,
          message: formData.message,
          condition: formData.conditionMetrics.length > 0
            ? [formData.conditionMetrics.map(Number)]
            : [[1]],
          isEnabled: true,
        };
        
        await createAction(createPayload);
        toast({ title: "Action Created", description: "Action created successfully." });
      }
  
      setIsDialogOpen(false);
      loadData();
    } catch {
      toast({ title: "Error", description: "Failed to save action.", variant: "destructive" });
    }
  };

  const handleDelete = async () => {
    if (!selectedAction) return;
    try {
      await deleteAction(selectedAction.id);
      toast({ title: "Action Deleted", description: "Action has been deleted successfully." });
      setIsDeleteOpen(false);
      setSelectedAction(null);
      loadData();
    } catch (error) {
      toast({ title: "Error", description: "Failed to delete action.", variant: "destructive" });
    }
  };

  const handleToggle = async (action: Action) => {
    try {
      if (action.isEnabled) {
        await disableAction(action.id);
        toast({ title: "Action Disabled", description: `${action.name} has been disabled.` });
      } else {
        await enableAction(action.id);
        toast({ title: "Action Enabled", description: `${action.name} has been enabled.` });
      }
      loadData();
    } catch (error) {
      toast({ title: "Error", description: "Failed to toggle action.", variant: "destructive" });
    }
  };

  const columns = [
    {
      key: "name",
      header: "NAME",
      cell: (action: Action) => (
        <div className="flex items-center gap-3">
          <div className={`w-2.5 h-2.5 rounded-full ${action.isEnabled ? "bg-success animate-pulse-soft" : "bg-muted-foreground"}`} />
          <span className="font-semibold text-foreground">{action.name}</span>
        </div>
      ),
    },
    {
      key: "type",
      header: "TYPE",
      cell: (action: Action) => (
        <div className="flex items-center gap-2">
          {action.actionType === "email" ? (
            <Mail className="h-4 w-4 text-primary" />
          ) : (
            <MessageSquare className="h-4 w-4 text-primary" />
          )}
          <span className="uppercase text-xs font-semibold tracking-wide text-muted-foreground">{action.actionType}</span>
        </div>
      ),
    },
    {
      key: "schedule",
      header: "SCHEDULE",
      cell: (action: Action) => (
        <span className="text-muted-foreground font-mono text-sm">
          {action.runOnDay} @ {action.runOnTime}
        </span>
      ),
    },
    {
      key: "to",
      header: "RECIPIENT",
      cell: (action: Action) => (
        <span className="text-muted-foreground font-mono text-sm">{action.to}</span>
      ),
    },
    {
      key: "status",
      header: "STATUS",
      cell: (action: Action) => (
        <Badge 
          variant={action.isEnabled ? "default" : "secondary"}
          className={action.isEnabled ? "bg-success/20 text-success border-success/30" : ""}
        >
          {action.isEnabled ? "ACTIVE" : "INACTIVE"}
        </Badge>
      ),
    },
    {
      key: "actions",
      header: "",
      className: "w-12",
      cell: (action: Action) => (
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" size="icon" className="h-8 w-8">
              <MoreHorizontal className="h-4 w-4" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end" className="bg-card border-border">
            {hasRole("updateAction") && (
              <DropdownMenuItem onClick={() => handleEdit(action)} className="cursor-pointer">
                <Pencil className="h-4 w-4 mr-2" />
                Edit
              </DropdownMenuItem>
            )}
            <DropdownMenuItem onClick={() => handleToggle(action)} className="cursor-pointer">
              {action.isEnabled ? (
                <>
                  <PowerOff className="h-4 w-4 mr-2" />
                  Disable
                </>
              ) : (
                <>
                  <Power className="h-4 w-4 mr-2 text-success" />
                  Enable
                </>
              )}
            </DropdownMenuItem>
            {hasRole("deleteAction") && (
              <>
                <DropdownMenuSeparator />
                <DropdownMenuItem
                  onClick={() => {
                    setSelectedAction(action);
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

  const timeOptions = Array.from({ length: 48 }, (_, i) => {
    const hour = Math.floor(i / 2);
    const minute = i % 2 === 0 ? "00" : "30";
    return `${hour.toString().padStart(2, "0")}:${minute}`;
  });

  const toApiActionType = (type: "email" | "sms"): "EMAIL" | "SMS" =>
    type.toUpperCase() as "EMAIL" | "SMS";

  return (
    <DashboardLayout
      title="Actions"
      subtitle="Manage your alert actions and notifications"
      actions={
        hasRole("createAction") && (
          <Button onClick={handleCreate} size="sm" className="gradient-primary hover:opacity-90">
            <Plus className="h-4 w-4 mr-2" />
            NEW ACTION
          </Button>
        )
      }
    >
      {/* Stats Header */}
      <div className="mb-6 p-4 rounded-lg bg-card border border-border flex items-center gap-6">
        <div className="flex items-center gap-3">
          <Zap className="h-5 w-5 text-primary" />
          <div>
            <p className="text-2xl font-bold text-foreground">{actions.filter(a => !a.isDeleted).length}</p>
            <p className="text-xs text-muted-foreground uppercase tracking-wide">Total Actions</p>
          </div>
        </div>
        <div className="h-8 w-px bg-border" />
        <div>
          <p className="text-2xl font-bold text-success">{actions.filter(a => a.isEnabled && !a.isDeleted).length}</p>
          <p className="text-xs text-muted-foreground uppercase tracking-wide">Active</p>
        </div>
      </div>

      <DataTable
        data={actions.filter((a) => !a.isDeleted)}
        columns={columns}
        emptyMessage="No actions configured yet"
        isLoading={isLoading}
      />

      {/* Create/Edit Dialog */}
      <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
        <DialogContent className="max-w-md bg-card border-border">
          <DialogHeader>
            <DialogTitle className="uppercase tracking-wide">{selectedAction ? "Edit Action" : "Create Action"}</DialogTitle>
            <DialogDescription>
              {selectedAction ? "Update the action configuration" : "Configure a new alert action"}
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label htmlFor="name" className="uppercase text-xs tracking-wide">Name</Label>
              <Input
                id="name"
                value={formData.name}
                onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                placeholder="e.g., Bug Alert"
                className="bg-muted border-border"
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label className="uppercase text-xs tracking-wide">Type</Label>
                <Select
                  value={formData.actionType}
                  onValueChange={(value: "email" | "sms") => setFormData({ ...formData, actionType: value })}
                >
                  <SelectTrigger className="bg-muted border-border">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent className="bg-card border-border">
                    <SelectItem value="email">Email</SelectItem>
                    <SelectItem value="sms">SMS</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              <div className="space-y-2">
                <Label htmlFor="to" className="uppercase text-xs tracking-wide">Recipient</Label>
                <Input
                  id="to"
                  value={formData.to}
                  onChange={(e) => setFormData({ ...formData, to: e.target.value })}
                  placeholder={formData.actionType === "email" ? "email@example.com" : "0509999999"}
                  className="bg-muted border-border"
                />
              </div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label className="uppercase text-xs tracking-wide">Day</Label>
                <Select
                  value={formData.runOnDay}
                  onValueChange={(value) => setFormData({ ...formData, runOnDay: value })}
                >
                  <SelectTrigger className="bg-muted border-border">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent className="bg-card border-border">
                    {DAYS.map((day) => (
                      <SelectItem key={day} value={day}>{day}</SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
              <div className="space-y-2">
                <Label className="uppercase text-xs tracking-wide">Time</Label>
                <Select
                  value={formData.runOnTime}
                  onValueChange={(value) => setFormData({ ...formData, runOnTime: value })}
                >
                  <SelectTrigger className="bg-muted border-border">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent className="max-h-60 bg-card border-border">
                    {timeOptions.map((time) => (
                      <SelectItem key={time} value={time}>{time}</SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </div>
            <div className="space-y-2">
              <Label htmlFor="message" className="uppercase text-xs tracking-wide">Message</Label>
              <Textarea
                id="message"
                value={formData.message}
                onChange={(e) => setFormData({ ...formData, message: e.target.value })}
                placeholder="Alert message content..."
                rows={3}
                className="bg-muted border-border"
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsDialogOpen(false)}>Cancel</Button>
            <Button onClick={handleSubmit} className="gradient-primary hover:opacity-90">
              {selectedAction ? "Update" : "Create"}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Delete Confirmation */}
      <AlertDialog open={isDeleteOpen} onOpenChange={setIsDeleteOpen}>
        <AlertDialogContent className="bg-card border-border">
          <AlertDialogHeader>
            <AlertDialogTitle className="uppercase tracking-wide">Delete Action</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{selectedAction?.name}"? This action cannot be undone.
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
