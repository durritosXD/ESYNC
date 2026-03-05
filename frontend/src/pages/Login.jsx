import React from 'react';

const Login = () => {
    const handleLogin = () => {
        // Triggers the Spring Boot backend OAuth2 process
        window.location.href = "http://localhost:8080/oauth2/authorization/google";
    };

    return (
        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100vh', background: '#121212', color: '#fff', fontFamily: 'Inter, sans-serif' }}>
            <div style={{ textAlign: 'center', padding: '40px', background: '#1e1e1e', borderRadius: '12px', boxShadow: '0 8px 30px rgba(0,0,0,0.5)' }}>
                <h1 style={{ marginBottom: '10px', fontSize: '2.5rem' }}>SmartiBox 📧</h1>
                <p style={{ marginBottom: '30px', color: '#aaa' }}>Log in to automatically categorize your latest emails.</p>
                <button
                    onClick={handleLogin}
                    style={{
                        padding: '12px 24px',
                        fontSize: '18px',
                        cursor: 'pointer',
                        background: '#ffffff',
                        color: '#000',
                        border: 'none',
                        borderRadius: '8px',
                        fontWeight: '600',
                        transition: 'transform 0.2s',
                    }}
                    onMouseOver={(e) => e.target.style.transform = 'scale(1.05)'}
                    onMouseOut={(e) => e.target.style.transform = 'scale(1)'}
                >
                    <img src="https://upload.wikimedia.org/wikipedia/commons/c/c1/Google_%22G%22_logo.svg" alt="Google" style={{ height: '20px', marginRight: '10px', verticalAlign: 'middle' }} />
                    Continue with Google
                </button>
            </div>
        </div>
    );
};

export default Login;
