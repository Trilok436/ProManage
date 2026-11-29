import { useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { useDispatch } from "react-redux";
import { api } from "../hooks/useAxios";
import { setWorkspaces, setCurrentWorkspace } from "../features/workspaceSlice";
import toast from "react-hot-toast";

const JoinWorkspace = () => {
  const { inviteId } = useParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();

  useEffect(() => {
    const acceptInvite = async () => {
      if (!inviteId) return;

      try {
        await api.post(`/workspaces/invites/${inviteId}/accept`);

        const res = await api.get("/workspaces");
        dispatch(setWorkspaces(res.data));
        if (res.data.length > 0) {
          const latestWs = res.data[res.data.length - 1];
          const [projectsRes, membersRes] = await Promise.all([
            api.get(`/projects/workspace/${latestWs.id}`),
            api.get(`/workspaces/${latestWs.id}/members`),
          ]);
          dispatch(
            setCurrentWorkspace({
              ...latestWs,
              projects: projectsRes.data,
              members: membersRes.data,
            }),
          );
        }

        toast.success("Joined workspace successfully!");
        navigate("/", { replace: true });
      } catch (err) {
        toast.error(
          "Failed to join: " + (err.response?.data?.message || "Invalid or expired invitation"),
        );
        navigate("/", { replace: true });
      }
    };
    acceptInvite();
  }, [inviteId, navigate, dispatch]);

  return <div className="p-10 text-center">Joining workspace...</div>;
};

export default JoinWorkspace;
