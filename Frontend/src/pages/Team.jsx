import { useEffect, useState } from "react";
import { UsersIcon, Search, UserPlus, Shield, Activity, Trash2 } from "lucide-react";
import InviteMemberDialog from "../components/InviteMemberDialog";
import { useSelector } from "react-redux";
import toast from "react-hot-toast";
import { api } from "../hooks/useAxios";
import { useAuth } from "../context/AuthContext";

const MemberAvatar = ({ user, sizeClass = "size-7" }) => {
  if (user?.avatarUrl) {
    return (
      <img
        src={user.avatarUrl}
        alt={user.name || "Member"}
        className={`${sizeClass} rounded-full object-cover bg-gray-200 dark:bg-zinc-800`}
      />
    );
  }
  return (
    <div
      className={`${sizeClass} rounded-full bg-blue-100 dark:bg-blue-900/40 text-blue-700 dark:text-blue-300 flex items-center justify-center text-xs font-semibold`}
    >
      {(user?.name?.[0] || user?.email?.[0] || "U").toUpperCase()}
    </div>
  );
};

const Team = () => {
  const { user: currentUser } = useAuth();
  const [tasks, setTasks] = useState([]);
  const [searchTerm, setSearchTerm] = useState("");
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [users, setUsers] = useState([]);
  const currentWorkspace = useSelector(
    (state) => state?.workspace?.currentWorkspace || null,
  );
  const projects = currentWorkspace?.projects || [];

  const currentMember = users.find((m) => m.user?.id === currentUser?.id);
  const isWorkspaceAdmin =
    currentMember?.role === "ADMIN" ||
    currentWorkspace?.owner?.id === currentUser?.id;

  const filteredUsers = users.filter(
    (member) =>
      member?.user?.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      member?.user?.email?.toLowerCase().includes(searchTerm.toLowerCase()),
  );

  const loadTeamData = async () => {
    if (!currentWorkspace?.id) return;
    try {
      const [membersRes, tasksRes] = await Promise.all([
        api.get(`/workspaces/${currentWorkspace.id}/members`),
        api.get(`/tasks/workspace/${currentWorkspace.id}`),
      ]);
      setUsers(membersRes.data);
      setTasks(tasksRes.data);
    } catch (err) {
      console.error("Error loading team data:", err);
    }
  };

  useEffect(() => {
    loadTeamData();
  }, [currentWorkspace?.id]);

  const handleRoleChange = async (memberId, newRole) => {
    try {
      await api.put(`/workspaces/${currentWorkspace.id}/members/${memberId}/role`, {
        role: newRole,
      });
      toast.success("Member role updated");
      await loadTeamData();
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to update role");
    }
  };

  const handleRemoveMember = async (memberId) => {
    if (!window.confirm("Remove this member from the workspace?")) return;
    try {
      await api.delete(`/workspaces/${currentWorkspace.id}/members/${memberId}`);
      toast.success("Member removed");
      await loadTeamData();
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to remove member");
    }
  };

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      {/* Header */}
      <div className="flex flex-col lg:flex-row justify-between items-start lg:items-center gap-6">
        <div>
          <h1 className="text-xl sm:text-2xl font-semibold text-gray-900 dark:text-white mb-1">
            Team
          </h1>
          <p className="text-gray-500 dark:text-zinc-400 text-sm">
            Manage team members and their roles
          </p>
        </div>
        {isWorkspaceAdmin && (
          <button
            onClick={() => setIsDialogOpen(true)}
            className="flex items-center px-5 py-2 rounded text-sm bg-gradient-to-br from-blue-500 to-blue-600 hover:opacity-90 text-white transition"
          >
            <UserPlus className="w-4 h-4 mr-2" /> Invite Member
          </button>
        )}
        <InviteMemberDialog
          isDialogOpen={isDialogOpen}
          setIsDialogOpen={setIsDialogOpen}
        />
      </div>

      {/* Stats Cards */}
      <div className="flex flex-wrap gap-4">
        {/* Total Members */}
        <div className="max-sm:w-full dark:bg-gradient-to-br dark:from-zinc-800/70 dark:to-zinc-900/50 border border-gray-300 dark:border-zinc-800 rounded-lg p-6">
          <div className="flex items-center justify-between gap-8 md:gap-22">
            <div>
              <p className="text-sm text-gray-500 dark:text-zinc-400">
                Total Members
              </p>
              <p className="text-xl font-bold text-gray-900 dark:text-white">
                {users.length}
              </p>
            </div>
            <div className="p-3 rounded-xl bg-blue-100 dark:bg-blue-500/10">
              <UsersIcon className="size-4 text-blue-500 dark:text-blue-200" />
            </div>
          </div>
        </div>

        {/* Active Projects */}
        <div className="max-sm:w-full dark:bg-gradient-to-br dark:from-zinc-800/70 dark:to-zinc-900/50 border border-gray-300 dark:border-zinc-800 rounded-lg p-6">
          <div className="flex items-center justify-between gap-8 md:gap-22">
            <div>
              <p className="text-sm text-gray-500 dark:text-zinc-400">
                Active Projects
              </p>
              <p className="text-xl font-bold text-gray-900 dark:text-white">
                {
                  projects.filter(
                    (p) => p.status !== "CANCELLED" && p.status !== "COMPLETED",
                  ).length
                }
              </p>
            </div>
            <div className="p-3 rounded-xl bg-emerald-100 dark:bg-emerald-500/10">
              <Activity className="size-4 text-emerald-500 dark:text-emerald-200" />
            </div>
          </div>
        </div>

        {/* Total Tasks */}
        <div className="max-sm:w-full dark:bg-gradient-to-br dark:from-zinc-800/70 dark:to-zinc-900/50 border border-gray-300 dark:border-zinc-800 rounded-lg p-6">
          <div className="flex items-center justify-between gap-8 md:gap-22">
            <div>
              <p className="text-sm text-gray-500 dark:text-zinc-400">
                Total Tasks
              </p>
              <p className="text-xl font-bold text-gray-900 dark:text-white">
                {tasks.length}
              </p>
            </div>
            <div className="p-3 rounded-xl bg-purple-100 dark:bg-purple-500/10">
              <Shield className="size-4 text-purple-500 dark:text-purple-200" />
            </div>
          </div>
        </div>
      </div>

      {/* Search */}
      <div className="relative max-w-md">
        <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 dark:text-zinc-400 size-3" />
        <input
          placeholder="Search team members..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          className="pl-8 w-full text-sm rounded-md border border-gray-300 dark:border-zinc-800 text-gray-900 dark:text-white placeholder-gray-400 dark:placeholder-zinc-400 py-2 focus:outline-none focus:border-blue-500"
        />
      </div>

      {/* Team Members */}
      <div className="w-full">
        {filteredUsers.length === 0 ? (
          <div className="col-span-full text-center py-16">
            <div className="w-24 h-24 mx-auto mb-6 bg-gray-200 dark:bg-zinc-800 rounded-full flex items-center justify-center">
              <UsersIcon className="w-12 h-12 text-gray-400 dark:text-zinc-500" />
            </div>
            <h3 className="text-xl font-semibold text-gray-900 dark:text-white mb-2">
              {users.length === 0
                ? "No team members yet"
                : "No members match your search"}
            </h3>
            <p className="text-gray-500 dark:text-zinc-400 mb-6">
              {users.length === 0
                ? "Invite team members to start collaborating"
                : "Try adjusting your search term"}
            </p>
          </div>
        ) : (
          <div className="max-w-4xl w-full">
            {/* Desktop Table */}
            <div className="hidden sm:block overflow-x-auto rounded-md border border-gray-200 dark:border-zinc-800">
              <table className="min-w-full divide-y divide-gray-200 dark:divide-zinc-800">
                <thead className="bg-gray-50 dark:bg-zinc-900/50">
                  <tr>
                    <th className="px-6 py-2.5 text-left font-medium text-sm">
                      Name
                    </th>
                    <th className="px-6 py-2.5 text-left font-medium text-sm">
                      Email
                    </th>
                    <th className="px-6 py-2.5 text-left font-medium text-sm">
                      Role
                    </th>
                    {isWorkspaceAdmin && (
                      <th className="px-6 py-2.5 text-right font-medium text-sm">
                        Actions
                      </th>
                    )}
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200 dark:divide-zinc-800">
                  {filteredUsers.map((member) => {
                    const isOwner =
                      currentWorkspace?.owner?.id === member.user?.id;
                    return (
                      <tr
                        key={member.id}
                        className="hover:bg-gray-50 dark:hover:bg-zinc-800/50 transition-colors"
                      >
                        <td className="px-6 py-2.5 whitespace-nowrap flex items-center gap-3">
                          <MemberAvatar user={member.user} />
                          <span className="text-sm text-zinc-800 dark:text-white truncate">
                            {member.user?.name || "Unknown User"}
                          </span>
                        </td>
                        <td className="px-6 py-2.5 whitespace-nowrap text-sm text-gray-500 dark:text-zinc-400">
                          {member.user?.email}
                        </td>
                        <td className="px-6 py-2.5 whitespace-nowrap">
                          {isWorkspaceAdmin && !isOwner ? (
                            <select
                              value={member.role}
                              onChange={(e) =>
                                handleRoleChange(member.id, e.target.value)
                              }
                              className="px-2 py-1 text-xs rounded-md border border-gray-200 dark:border-zinc-700 bg-white dark:bg-zinc-900"
                            >
                              <option value="MEMBER">MEMBER</option>
                              <option value="ADMIN">ADMIN</option>
                            </select>
                          ) : (
                            <span
                              className={`px-2 py-1 text-xs rounded-md ${
                                member.role === "ADMIN"
                                  ? "bg-purple-100 dark:bg-purple-500/20 text-purple-500 dark:text-purple-400"
                                  : "bg-gray-200 dark:bg-zinc-700 text-gray-700 dark:text-zinc-300"
                              }`}
                            >
                              {member.role || "MEMBER"}
                            </span>
                          )}
                        </td>
                        {isWorkspaceAdmin && (
                          <td className="px-6 py-2.5 whitespace-nowrap text-right">
                            {!isOwner && (
                              <button
                                onClick={() => handleRemoveMember(member.id)}
                                className="text-red-500 hover:text-red-700 p-1 rounded"
                                title="Remove member"
                              >
                                <Trash2 className="size-4" />
                              </button>
                            )}
                          </td>
                        )}
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>

            {/* Mobile Cards */}
            <div className="sm:hidden space-y-3">
              {filteredUsers.map((member) => (
                <div
                  key={member.id}
                  className="p-4 border border-gray-200 dark:border-zinc-800 rounded-md bg-white dark:bg-zinc-900"
                >
                  <div className="flex items-center gap-3 mb-2">
                    <MemberAvatar user={member.user} sizeClass="size-9" />
                    <div>
                      <p className="font-medium text-gray-900 dark:text-white">
                        {member.user?.name || "Unknown User"}
                      </p>
                      <p className="text-sm text-gray-500 dark:text-zinc-400">
                        {member.user?.email}
                      </p>
                    </div>
                  </div>
                  <div>
                    <span
                      className={`px-2 py-1 text-xs rounded-md ${
                        member.role === "ADMIN"
                          ? "bg-purple-100 dark:bg-purple-500/20 text-purple-500 dark:text-purple-400"
                          : "bg-gray-200 dark:bg-zinc-700 text-gray-700 dark:text-zinc-300"
                      }`}
                    >
                      {member.role || "MEMBER"}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default Team;
