import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { api } from "../hooks/useAxios";

export const fetchTasksByProject = createAsyncThunk(
  "tasks/fetchByProject",
  async (projectId, { rejectWithValue }) => {
    try {
      const res = await api.get(`/tasks/project/${projectId}`);
      return res.data;
    } catch (err) {
      return rejectWithValue(err.response?.data?.message || "Failed to load tasks");
    }
  },
);

export const updateTaskStatus = createAsyncThunk(
  "tasks/updateStatus",
  async ({ taskId, status }, { rejectWithValue }) => {
    try {
      const response = await api.put(`/tasks/${taskId}/status`, { status });
      return response.data;
    } catch (err) {
      return rejectWithValue(err.response?.data?.message || "Failed to update task status");
    }
  },
);

export const deleteTasks = createAsyncThunk(
  "tasks/deleteMany",
  async ({ ids, projectId }, { rejectWithValue }) => {
    try {
      await Promise.all(ids.map((id) => api.delete(`/tasks/${id}`)));
      const res = await api.get(`/tasks/project/${projectId}`);
      return res.data;
    } catch (err) {
      return rejectWithValue(err.response?.data?.message || "Failed to delete tasks");
    }
  },
);

const taskSlice = createSlice({
  name: "tasks",
  initialState: { tasks: [] },
  reducers: {
    setTasks: (state, action) => {
      state.tasks = action.payload;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchTasksByProject.fulfilled, (state, action) => {
        state.tasks = action.payload;
      })
      .addCase(updateTaskStatus.fulfilled, (state, action) => {
        state.tasks = state.tasks.map((task) =>
          task.id === action.payload.id ? action.payload : task,
        );
      })
      .addCase(deleteTasks.fulfilled, (state, action) => {
        state.tasks = action.payload;
      });
  },
});

export const { setTasks } = taskSlice.actions;
export default taskSlice.reducer;
