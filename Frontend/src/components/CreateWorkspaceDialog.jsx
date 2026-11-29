import { useState } from "react";
import { api } from "../hooks/useAxios";
import { XIcon } from "lucide-react";
import { useDispatch } from "react-redux";
import toast from "react-hot-toast";
import { setWorkspaces, setCurrentWorkspace } from "../features/workspaceSlice";

const CreateWorkspaceDialog = ({ open, setOpen }) => {
  const [name, setName] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);
  const dispatch = useDispatch();

  if (!open) return null;

  const handleCreate = async (e) => {
    e?.preventDefault();
    if (!name.trim()) return;
    setIsSubmitting(true);

    try {
      const createdRes = await api.post("/workspaces", { name: name.trim() });
      const createdWs = createdRes.data;

      const [res, membersRes] = await Promise.all([
        api.get("/workspaces"),
        api.get(`/workspaces/${createdWs.id}/members`),
      ]);
      dispatch(setWorkspaces(res.data));

      dispatch(
        setCurrentWorkspace({
          ...createdWs,
          projects: [],
          members: membersRes.data,
        }),
      );

      toast.success("Workspace created!");
      setOpen(false);
      setName("");
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to create workspace");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <form
        onSubmit={handleCreate}
        className="bg-white dark:bg-zinc-900 p-6 rounded w-96 border border-zinc-200 dark:border-zinc-800"
      >
        <div className="flex justify-between mb-4">
          <h2 className="text-lg font-medium text-zinc-900 dark:text-zinc-100">
            Create Workspace
          </h2>
          <button
            type="button"
            onClick={() => setOpen(false)}
            className="text-zinc-500 hover:text-zinc-700 dark:text-zinc-400 dark:hover:text-zinc-200"
          >
            <XIcon size={20} />
          </button>
        </div>

        <input
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Workspace name"
          className="w-full border border-zinc-300 dark:border-zinc-700 p-2 rounded bg-transparent text-zinc-900 dark:text-zinc-100 mb-4"
          autoFocus
          required
        />

        <button
          type="submit"
          disabled={isSubmitting}
          className="w-full bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded transition-colors disabled:opacity-50"
        >
          {isSubmitting ? "Creating..." : "Create"}
        </button>
      </form>
    </div>
  );
};

export default CreateWorkspaceDialog;
