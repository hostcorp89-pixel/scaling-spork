import React, { useState, useEffect, useContext } from 'react';
import { AppContext } from './App';

function TicketsTab() {
  const { api } = useContext(AppContext);
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchTickets = async () => {
      if (!api) return;
      
      try {
        setLoading(true);
        const response = await api.get('/tickets');
        
        // Handle different possible response formats
        if (Array.isArray(response.data)) {
          setTickets(response.data);
        } else if (response.data && typeof response.data === 'object') {
          // If it's an object, convert to array format
          if (response.data.tickets && Array.isArray(response.data.tickets)) {
            setTickets(response.data.tickets);
          } else {
            // Convert object properties to array
            const ticketsArray = Object.values(response.data).filter(item => 
              item && (typeof item === 'object' || typeof item === 'string')
            );
            setTickets(ticketsArray);
          }
        } else {
          setTickets([]);
        }
      } catch (err) {
        console.error('Error fetching tickets:', err);
        setError(err.response?.data?.detail || 'Не удалось загрузить тикеты');
        setTickets([]);
      } finally {
        setLoading(false);
      }
    };

    fetchTickets();
  }, [api]);

  if (loading) {
    return (
      <div className="bg-white shadow overflow-hidden sm:rounded-lg">
        <div className="px-4 py-5 sm:px-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900">Тикеты в техподдержку</h3>
        </div>
        <div className="px-4 py-5 sm:p-6 text-center">
          <div className="inline-block animate-spin rounded-full h-8 w-8 border-t-2 border-b-2 border-blue-500"></div>
          <p className="mt-2 text-gray-600">Загрузка тикетов...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-white shadow overflow-hidden sm:rounded-lg">
        <div className="px-4 py-5 sm:px-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900">Тикеты в техподдержку</h3>
        </div>
        <div className="px-4 py-5 sm:p-6">
          <div className="rounded-md bg-red-50 p-4">
            <div className="flex">
              <div className="flex-shrink-0">
                <svg className="h-5 w-5 text-red-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
                </svg>
              </div>
              <div className="ml-3">
                <h3 className="text-sm font-medium text-red-800">{error}</h3>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-white shadow overflow-hidden sm:rounded-lg">
      <div className="px-4 py-5 sm:px-6">
        <h3 className="text-lg leading-6 font-medium text-gray-900">Тикеты в техподдержку</h3>
        <p className="mt-1 max-w-2xl text-sm text-gray-500">Ваши запросы в техническую поддержку</p>
      </div>
      <div className="border-t border-gray-200">
        {tickets.length === 0 ? (
          <div className="px-4 py-5 sm:p-6 text-center">
            <p className="text-gray-500">У вас нет активных тикетов</p>
          </div>
        ) : (
          <ul className="divide-y divide-gray-200">
            {tickets.map((ticket, index) => (
              <li key={index} className="px-4 py-4 sm:px-6">
                <div className="flex items-center justify-between">
                  <div className="text-sm font-medium text-gray-900">
                    {ticket.subject || ticket.title || `Тикет #${ticket.id || index + 1}`}
                  </div>
                  <div className="flex items-center space-x-2">
                    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${
                      (ticket.status || ticket.state || '').toLowerCase().includes('open') || 
                      (ticket.status || ticket.state || '').toLowerCase().includes('new') ?
                      'bg-green-100 text-green-800' : 
                      'bg-blue-100 text-blue-800'
                    }`}>
                      {ticket.status || ticket.state || 'Неизвестен'}
                    </span>
                    <span className="text-sm text-gray-500">
                      {ticket.date || ticket.datetime || 'Дата не указана'}
                    </span>
                  </div>
                </div>
                <div className="mt-2">
                  <p className="text-sm text-gray-700">
                    {ticket.message || ticket.text || ticket.content || 'Сообщение отсутствует'}
                  </p>
                </div>
                {ticket.answers && Array.isArray(ticket.answers) && ticket.answers.length > 0 && (
                  <div className="mt-4 space-y-3">
                    {ticket.answers.map((answer, answerIndex) => (
                      <div key={answerIndex} className="bg-blue-50 p-3 rounded-md">
                        <div className="flex justify-between">
                          <span className="text-xs font-medium text-blue-800">Ответ техподдержки</span>
                          <span className="text-xs text-blue-600">{answer.date || answer.datetime || 'Дата не указана'}</span>
                        </div>
                        <p className="mt-1 text-sm text-blue-700">{answer.message || answer.text || answer.content || 'Ответ отсутствует'}</p>
                      </div>
                    ))}
                  </div>
                )}
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}

export default TicketsTab;