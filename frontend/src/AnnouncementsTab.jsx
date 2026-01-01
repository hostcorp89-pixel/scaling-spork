import React, { useState, useEffect, useContext } from 'react';
import { AppContext } from './App';

function AnnouncementsTab() {
  const { api } = useContext(AppContext);
  const [announcements, setAnnouncements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [markingAllRead, setMarkingAllRead] = useState(false);

  useEffect(() => {
    const fetchAnnouncements = async () => {
      if (!api) return;
      
      try {
        setLoading(true);
        const response = await api.get('/announcements');
        
        // Handle different possible response formats
        if (Array.isArray(response.data)) {
          setAnnouncements(response.data);
        } else if (response.data && typeof response.data === 'object') {
          // If it's an object, convert to array format
          if (response.data.announcements && Array.isArray(response.data.announcements)) {
            setAnnouncements(response.data.announcements);
          } else {
            // Convert object properties to array
            const announcementsArray = Object.values(response.data).filter(item => 
              item && (typeof item === 'object' || typeof item === 'string')
            );
            setAnnouncements(announcementsArray);
          }
        } else {
          setAnnouncements([]);
        }
      } catch (err) {
        console.error('Error fetching announcements:', err);
        setError(err.response?.data?.detail || 'Не удалось загрузить объявления');
        setAnnouncements([]);
      } finally {
        setLoading(false);
      }
    };

    fetchAnnouncements();
  }, [api]);

  const markAllAsRead = async () => {
    if (!api) return;
    
    try {
      setMarkingAllRead(true);
      await api.post('/announcements/read-all');
      
      // Clear all announcements after marking as read
      setAnnouncements([]);
    } catch (err) {
      console.error('Error marking announcements as read:', err);
      setError(err.response?.data?.detail || 'Не удалось отметить объявления как прочитанные');
    } finally {
      setMarkingAllRead(false);
    }
  };

  if (loading) {
    return (
      <div className="bg-white shadow overflow-hidden sm:rounded-lg">
        <div className="px-4 py-5 sm:px-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900">Объявления</h3>
        </div>
        <div className="px-4 py-5 sm:p-6 text-center">
          <div className="inline-block animate-spin rounded-full h-8 w-8 border-t-2 border-b-2 border-blue-500"></div>
          <p className="mt-2 text-gray-600">Загрузка объявлений...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-white shadow overflow-hidden sm:rounded-lg">
        <div className="px-4 py-5 sm:px-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900">Объявления</h3>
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
        <h3 className="text-lg leading-6 font-medium text-gray-900">Объявления</h3>
        <p className="mt-1 max-w-2xl text-sm text-gray-500">Публичные объявления от провайдера</p>
      </div>
      <div className="border-t border-gray-200">
        {announcements.length === 0 ? (
          <div className="px-4 py-5 sm:p-6 text-center">
            <p className="text-gray-500">Объявлений нет</p>
          </div>
        ) : (
          <ul className="divide-y divide-gray-200">
            {announcements.map((announcement, index) => (
              <li key={index} className="px-4 py-4 sm:px-6">
                <div className="flex items-center justify-between">
                  <div className="text-sm font-medium text-gray-900">
                    {announcement.title || announcement.subject || `Объявление #${index + 1}`}
                  </div>
                  <div className="text-sm text-gray-500">
                    {announcement.date || announcement.datetime || 'Дата не указана'}
                  </div>
                </div>
                <div className="mt-2">
                  <p className="text-sm text-gray-700">
                    {announcement.content || announcement.text || announcement.message || 'Содержание отсутствует'}
                  </p>
                </div>
                {announcement.priority && (
                  <div className="mt-2 inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                    {announcement.priority}
                  </div>
                )}
              </li>
            ))}
          </ul>
        )}
        
        {announcements.length > 0 && (
          <div className="border-t border-gray-200 px-4 py-4 sm:px-6">
            <button
              onClick={markAllAsRead}
              disabled={markingAllRead}
              className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50"
            >
              {markingAllRead ? (
                <>
                  <div className="inline-block animate-spin rounded-full h-4 w-4 border-t-2 border-b-2 border-white mr-2"></div>
                  Отметка...
                </>
              ) : (
                'Отметить все как прочитанные'
              )}
            </button>
          </div>
        )}
      </div>
    </div>
  );
}

export default AnnouncementsTab;