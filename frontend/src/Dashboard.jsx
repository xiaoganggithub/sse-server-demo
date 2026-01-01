import React, { useEffect, useState, useRef } from 'react';

const Dashboard = ({ userId }) => {
    const [connectionStatus, setConnectionStatus] = useState('DISCONNECTED');
    const [messages, setMessages] = useState([]);
    const [targetUser, setTargetUser] = useState('');
    const [notificationText, setNotificationText] = useState('Hello from SSE!');
    const eventSourceRef = useRef(null);
    const messagesEndRef = useRef(null);

    const connect = () => {
        if (eventSourceRef.current) {
            eventSourceRef.current.close();
        }

        setConnectionStatus('CONNECTING');
        const es = new EventSource(`/sse/subscribe/${userId}`);

        es.onopen = () => {
            setConnectionStatus('CONNECTED');
            addMessage({ type: 'SYSTEM', content: 'Connection established', timestamp: Date.now() });
        };

        es.onmessage = (event) => {
            try {
                const data = JSON.parse(event.data);
                addMessage({ type: 'EVENT', content: data, timestamp: Date.now() });
            } catch (e) {
                addMessage({ type: 'EVENT', content: event.data, timestamp: Date.now() });
            }
        };

        es.onerror = (err) => {
            setConnectionStatus('DISCONNECTED');
            addMessage({ type: 'ERROR', content: 'Connection lost', timestamp: Date.now() });
            es.close();
            // Simple reconnect logic (exponential backoff could be better)
            setTimeout(connect, 3000);
        };

        eventSourceRef.current = es;
    };

    useEffect(() => {
        connect();
        return () => {
            if (eventSourceRef.current) eventSourceRef.current.close();
        };
    }, [userId]);

    const addMessage = (msg) => {
        setMessages(prev => [...prev.slice(-49), msg]); // Keep last 50
    };

    // Scroll to bottom
    useEffect(() => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    }, [messages]);

    const triggerNotification = async () => {
        try {
            await fetch('/api/notify', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ userId: targetUser || userId, payload: notificationText })
            });
        } catch (e) {
            console.error('Failed to send', e);
        }
    };

    const triggerBroadcast = async () => {
        try {
            await fetch('/api/broadcast', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ payload: notificationText })
            });
        } catch (e) {
            console.error('Failed to broadcast', e);
        }
    };

    return (
        <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden">
            {/* Status Bar */}
            <div className={`px-6 py-3 border-b border-slate-100 flex items-center justify-between
        ${connectionStatus === 'CONNECTED' ? 'bg-emerald-50' : 'bg-rose-50'}`}>
                <div className="flex items-center space-x-2">
                    <div className={`w-2.5 h-2.5 rounded-full ${connectionStatus === 'CONNECTED' ? 'bg-emerald-500 animate-pulse' : 'bg-rose-500'}`} />
                    <span className={`text-sm font-medium ${connectionStatus === 'CONNECTED' ? 'text-emerald-700' : 'text-rose-700'}`}>
                        {connectionStatus}
                    </span>
                </div>
                <button onClick={connect} className="text-xs text-slate-500 hover:text-slate-800 underline">
                    Reconnect
                </button>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 divide-y md:divide-y-0 md:divide-x divide-slate-100">

                {/* Controls */}
                <div className="p-6 space-y-6">
                    <h2 className="text-lg font-semibold text-slate-800">Actions</h2>
                    <div className="space-y-4">
                        <div>
                            <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-1">Message</label>
                            <input
                                type="text"
                                value={notificationText}
                                onChange={(e) => setNotificationText(e.target.value)}
                                className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition"
                            />
                        </div>
                        <div>
                            <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-1">Target User ID (Empty = Self)</label>
                            <input
                                type="text"
                                value={targetUser}
                                onChange={(e) => setTargetUser(e.target.value)}
                                placeholder={userId}
                                className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition"
                            />
                        </div>
                        <div className="grid grid-cols-2 gap-3 pt-2">
                            <button
                                onClick={triggerNotification}
                                className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium rounded-lg transition shadow-sm active:scale-95"
                            >
                                Send Unicast
                            </button>
                            <button
                                onClick={triggerBroadcast}
                                className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-medium rounded-lg transition shadow-sm active:scale-95"
                            >
                                Broadcast
                            </button>
                        </div>
                    </div>
                </div>

                {/* Console / Logs */}
                <div className="md:col-span-2 bg-slate-50 h-[500px] flex flex-col">
                    <div className="px-4 py-3 border-b border-slate-200">
                        <h2 className="text-sm font-semibold text-slate-700">Event Stream</h2>
                    </div>
                    <div className="flex-1 overflow-y-auto p-4 space-y-2 font-mono text-sm">
                        {messages.length === 0 && (
                            <div className="text-slate-400 text-center mt-20 italic">No events received yet...</div>
                        )}
                        {messages.map((msg, i) => {
                            const content = msg.content;
                            const isSseMessage = content && typeof content === 'object' && 'type' in content && 'payload' in content;

                            return (
                                <div key={i} className={`p-2 rounded border ${msg.type === 'ERROR' ? 'bg-red-50 border-red-100 text-red-700' :
                                        msg.type === 'SYSTEM' ? 'bg-slate-100 border-slate-200 text-slate-600' :
                                            'bg-white border-slate-200 shadow-sm text-slate-800'
                                    }`}>
                                    <div className="flex justify-between items-start opacity-75 mb-1">
                                        <div className="flex items-center gap-2">
                                            <span className="text-[10px] font-bold tracking-wider">{msg.type}</span>
                                            {isSseMessage && <span className="text-[10px] bg-blue-100 text-blue-700 px-1 rounded">{content.type}</span>}
                                        </div>
                                        <span className="text-[10px]">{new Date(msg.timestamp).toLocaleTimeString()}</span>
                                    </div>
                                    <div className="break-all whitespace-pre-wrap font-mono text-xs">
                                        {isSseMessage ? (
                                            <>
                                                {content.id && <div className="text-slate-400 text-[10px] mb-1">ID: {content.id}</div>}
                                                <div>{typeof content.payload === 'object' ? JSON.stringify(content.payload, null, 2) : content.payload}</div>
                                            </>
                                        ) : (
                                            typeof content === 'object' ? JSON.stringify(content, null, 2) : content
                                        )}
                                    </div>
                                </div>
                            );
                        })}
                        <div ref={messagesEndRef} />
                    </div>
                </div>

            </div>
        </div>
    );
};

export default Dashboard;
