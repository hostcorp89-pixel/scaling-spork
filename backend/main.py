from fastapi import FastAPI, HTTPException, Depends, Request
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import Optional, Dict, Any
import httpx
import xml.etree.ElementTree as ET
import json
from datetime import datetime, timedelta
import secrets
from fastapi.responses import JSONResponse
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials

app = FastAPI(title="iG26 Personal Account API Proxy", version="1.0.0")

# Add CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # In production, specify exact origins
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Security scheme
security = HTTPBearer()

# In-memory session store (in production, use Redis or database)
sessions = {}

class LoginRequest(BaseModel):
    login: str
    password: str

class CardPaymentRequest(BaseModel):
    card_number: str

class SessionData(BaseModel):
    login: str
    password: str
    session_id: str
    expires_at: datetime

def create_session(login: str, password: str) -> str:
    """Create a new session and store credentials"""
    session_id = secrets.token_urlsafe(32)
    expires_at = datetime.utcnow() + timedelta(hours=1)  # 1 hour session
    
    session_data = SessionData(
        login=login,
        password=password,
        session_id=session_id,
        expires_at=expires_at
    )
    
    sessions[session_id] = session_data
    return session_id

def get_session_data(session_id: str) -> Optional[SessionData]:
    """Retrieve session data by session_id"""
    session_data = sessions.get(session_id)
    if session_data and session_data.expires_at < datetime.utcnow():
        # Session expired
        del sessions[session_id]
        return None
    return session_data

def xml_to_dict(element):
    """Convert XML element to dictionary"""
    result = {}
    
    # Add attributes
    if element.attrib:
        result.update(element.attrib)
    
    # Add text content if present and no children
    if element.text and not element.text.isspace():
        if len(element) == 0:  # No children
            return element.text
        else:
            result['text'] = element.text
    
    # Process children
    for child in element:
        child_data = xml_to_dict(child)
        if child.tag in result:
            # Handle multiple children with same tag
            if not isinstance(result[child.tag], list):
                result[child.tag] = [result[child.tag]]
            result[child.tag].append(child_data)
        else:
            result[child.tag] = child_data
    
    return result

async def make_xmlagent_request(session_data: SessionData, params: Dict[str, Any]) -> Dict[str, Any]:
    """Make request to XMLAgent API and return JSON response"""
    async with httpx.AsyncClient() as client:
        # Base URL for iG26 XMLAgent
        base_url = "https://my.ig26.ru/"
        
        # Add authentication parameters
        params.update({
            'login': session_data.login,
            'password': session_data.password,
            'xmlagent': 'true'
        })
        
        try:
            response = await client.get(base_url, params=params, timeout=10.0)
            
            if response.status_code != 200:
                raise HTTPException(status_code=response.status_code, detail="API request failed")
            
            # Parse XML response
            root = ET.fromstring(response.text)
            result = xml_to_dict(root)
            
            return result
            
        except httpx.TimeoutException:
            raise HTTPException(status_code=408, detail="API request timeout")
        except ET.ParseError:
            raise HTTPException(status_code=500, detail="Invalid XML response from API")
        except Exception as e:
            raise HTTPException(status_code=500, detail=f"API request error: {str(e)}")

@app.post("/api/login")
async def login(login_data: LoginRequest):
    """Authenticate user and create session"""
    # First, verify credentials using justauth
    params = {'justauth': 'true'}
    async with httpx.AsyncClient() as client:
        base_url = "https://my.ig26.ru/"
        auth_params = {
            'login': login_data.login,
            'password': login_data.password,
            'xmlagent': 'true',
            'justauth': 'true'
        }
        
        try:
            response = await client.get(base_url, params=auth_params, timeout=10.0)
            
            if response.status_code != 200:
                raise HTTPException(status_code=401, detail="Invalid credentials")
            
            # Check if authentication was successful
            root = ET.fromstring(response.text)
            auth_result = xml_to_dict(root)
            
            # If we get a response without error, authentication is successful
            if 'error' in auth_result:
                raise HTTPException(status_code=401, detail="Invalid credentials")
            
            # Create session
            session_id = create_session(login_data.login, login_data.password)
            
            # Get full user profile
            profile_params = {}
            profile_data = await make_xmlagent_request(
                SessionData(login=login_data.login, password=login_data.password, session_id=session_id, expires_at=datetime.utcnow()), 
                profile_params
            )
            
            return {"session_id": session_id, "profile": profile_data}
            
        except httpx.TimeoutException:
            raise HTTPException(status_code=408, detail="Authentication timeout")
        except ET.ParseError:
            raise HTTPException(status_code=500, detail="Invalid XML response from API")
        except Exception as e:
            raise HTTPException(status_code=500, detail=f"Authentication error: {str(e)}")

@app.get("/api/profile")
async def get_profile(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Get user profile data"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {}
    return await make_xmlagent_request(session_data, params)

@app.get("/api/payments")
async def get_payments(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Get payment history"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'payments': 'true'}
    return await make_xmlagent_request(session_data, params)

@app.get("/api/announcements")
async def get_announcements(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Get announcements"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'announcements': 'true'}
    return await make_xmlagent_request(session_data, params)

@app.post("/api/announcements/read-all")
async def mark_announcements_read(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Mark all announcements as read"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'annreadall': 'true'}
    return await make_xmlagent_request(session_data, params)

@app.get("/api/tickets")
async def get_tickets(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Get support tickets"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'tickets': 'true'}
    return await make_xmlagent_request(session_data, params)

@app.get("/api/opayz")
async def get_opayz_methods(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Get available payment methods including OpayZ"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'opayz': 'true'}
    return await make_xmlagent_request(session_data, params)

@app.get("/api/agent-assigned")
async def get_agent_assigned(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Get agent assigned data"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'agentassigned': 'true'}
    return await make_xmlagent_request(session_data, params)

@app.get("/api/ukv")
async def get_ukv(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Get UKV data"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'ukv': 'true'}
    return await make_xmlagent_request(session_data, params)

@app.get("/api/credit/check")
async def check_credit_eligibility(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Check if user is eligible for credit"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'module': 'creditor', 'agentcredit': 'true', 'justcheck': 'true'}
    return await make_xmlagent_request(session_data, params)

@app.post("/api/credit/request")
async def request_credit(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Request temporary credit"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'module': 'creditor', 'agentcredit': 'true'}
    return await make_xmlagent_request(session_data, params)

@app.post("/api/paycard")
async def pay_with_card(card_data: CardPaymentRequest, credentials: HTTPAuthorizationCredentials = Depends(security)):
    """Pay using a payment card"""
    session_id = credentials.credentials
    session_data = get_session_data(session_id)
    
    if not session_data:
        raise HTTPException(status_code=401, detail="Invalid or expired session")
    
    params = {'module': 'paycards', 'agentpaycards': 'true', 'paycard': card_data.card_number}
    return await make_xmlagent_request(session_data, params)

@app.get("/api/health")
async def health_check():
    """Health check endpoint"""
    return {"status": "ok", "timestamp": datetime.utcnow()}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)