import { createSlice } from "@reduxjs/toolkit";

const workspaceSlice = createSlice({
  name: "workspace",
  initialState: {
    workspaces: [],
    currentWorkspace: null,
    loading: false,
  },
  reducers: {
    setWorkspaces: (state, action) => {
      state.workspaces = Array.isArray(action.payload)
        ? action.payload
        : [action.payload];
    },
    setCurrentWorkspace: (state, action) => {
      state.currentWorkspace = action.payload;
    },
    setLoading: (state, action) => {
      state.loading = action.payload;
    },
  },
});

export const { setWorkspaces, setCurrentWorkspace, setLoading } = workspaceSlice.actions;
export default workspaceSlice.reducer;
