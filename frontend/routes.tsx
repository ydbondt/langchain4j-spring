import MainView from "Frontend/views/MainView.js";
import {
    createBrowserRouter,
    RouteObject
} from "react-router-dom";
import ChatView from "Frontend/views/chat/ChatView";
import StreamChatView from "Frontend/views/streamchat/StreamChatView";
import StreamAssistantView from "Frontend/views/streamassistant/StreamAssistantView";
import IngestDataView from "Frontend/views/ingestdata/IngestDataView";
import ExtractDataView from "Frontend/views/extractdata/ExtractDataView";
import IngestOperationView from "Frontend/views/ingestoperation/IngestOperationView";

export const routes: readonly RouteObject[] = [
    {
        path: "/",
        element: <MainView />,
        children: [
            { path: '/chat', element: <ChatView /> },
            { path: '/stream-chat', element: <StreamChatView /> },
            { path: '/stream-assistant', element: <StreamAssistantView /> },
            { path: '/ingest-data', element: <IngestDataView /> },
            { path: '/ingest-operation', element: <IngestOperationView /> },
            { path: '/extract-data', element: <ExtractDataView /> },
        ],
    },
];

export const router = createBrowserRouter([...routes], {basename: new URL(document.baseURI).pathname });
