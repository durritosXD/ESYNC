import React, { useEffect, useState } from 'react';
import axios from 'axios';

axios.defaults.withCredentials = true; // Send session cookies

const Dashboard = () => {
    const [user, setUser] = useState(null);
    const [emails, setEmails] = useState([]);
    const [loading, setLoading] = useState(true);
    const [syncing, setSyncing] = useState(false);

    useEffect(() => {
        // 1. Fetch current user
        axios.get('http://localhost:8080/api/auth/me')
            .then(res => {
                setUser(res.data);
                fetchEmails();
            })
            .catch(err => {
                // Not logged in, redirect to login
                window.location.href = '/';
            });
    }, []);

    const fetchEmails = () => {
        axios.get('http://localhost:8080/api/emails')
            .then(res => {
                setEmails(res.data);
                setLoading(false);
            })
            .catch(err => setLoading(false));
    };

    const handleSync = () => {
        setSyncing(true);
        axios.post('http://localhost:8080/api/emails/sync')
            .then(res => {
                fetchEmails();
                setSyncing(false);
            })
            .catch(err => setSyncing(false));
    };

    if (loading) return <div style={{ color: '#fff', textAlign: 'center', marginTop: '50px' }}>Loading...</div>;

    return (
        <div style={{ background: '#121212', minHeight: '100vh', color: '#fff', fontFamily: 'Inter, sans-serif', padding: '40px' }}>
            <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid #333', paddingBottom: '20px', marginBottom: '30px' }}>
                <h2>Welcome, {user?.name} 📧</h2>
                <button
                    onClick={handleSync}
                    disabled={syncing}
                    style={{ padding: '8px 16px', background: syncing ? '#555' : '#007BFF', color: '#fff', border: 'none', borderRadius: '4px', cursor: 'pointer' }}
                >
                    {syncing ? 'Scanning Inbox...' : 'Scan Latest Emails (2 days)'}
                </button>
            </header>

            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '20px' }}>
                {emails.map(email => (
                    <div key={email.id} style={{ background: '#1e1e1e', padding: '20px', borderRadius: '8px', borderLeft: `4px solid ${getColor(email.category)}` }}>
                        <span style={{ fontSize: '12px', background: '#333', padding: '4px 8px', borderRadius: '4px', display: 'inline-block', marginBottom: '10px' }}>
                            {email.category}
                        </span>
                        <h4 style={{ margin: '0 0 10px 0' }}>{email.subject}</h4>
                        <p style={{ fontSize: '14px', color: '#aaa', margin: '0 0 10px 0' }}>From: {email.sender}</p>
                        <p style={{ fontSize: '13px', color: '#ccc', margin: 0 }}>{email.snippet}</p>
                    </div>
                ))}

                {emails.length === 0 && <p style={{ color: '#aaa' }}>No recent emails categorized. Click Scan!</p>}
            </div>
        </div>
    );
};

const getColor = (category) => {
    switch (category) {
        case 'Hackathon': return '#FF4081';
        case 'Events': return '#00E676';
        case 'Exam information': return '#FF3D00';
        case 'Payment information': return '#FFD600';
        case 'ODs': return '#2979FF';
        case 'Important announcement': return '#D50000';
        default: return '#9E9E9E';
    }
};

export default Dashboard;
