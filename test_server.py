#!/usr/bin/env python3
# -*- coding: utf-8 -*-
import os
import http.server
import socketserver
import webbrowser
import threading
import time

# Test Web App Server
PORT = 8000
HTML_FILE = "test_web_generation.html"

def start_server():
    """Start local HTTP server"""
    try:
        os.chdir(os.path.dirname(os.path.abspath(__file__)))
        
        class CustomHandler(http.server.SimpleHTTPRequestHandler):
            def log_message(self, format, *args):
                pass  # Suppress server logs
        
        with socketserver.TCPServer(("", PORT), CustomHandler) as httpd:
            print(f"🌐 Server running at http://localhost:{PORT}/")
            print(f"📱 Open http://localhost:{PORT}/{HTML_FILE} in browser")
            print("⚠️ Press Ctrl+C to stop server")
            
            # Auto-open browser after 1 second
            def open_browser():
                time.sleep(1)
                try:
                    webbrowser.open(f"http://localhost:{PORT}/{HTML_FILE}")
                except:
                    pass
            
            threading.Thread(target=open_browser, daemon=True).start()
            httpd.serve_forever()
            
    except KeyboardInterrupt:
        print("\n🛑 Server stopped")
    except Exception as e:
        print(f"❌ Server error: {e}")

if __name__ == "__main__":
    print("🚀 Test Web App Server")
    print("=" * 40)
    start_server()