import React from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import App from './App';
import './styles.css';

// 用途：建立 React 網頁，BrowserRouter 讓網址可以切換不同頁面。
createRoot(document.getElementById('root')).render(<BrowserRouter><App /></BrowserRouter>);
