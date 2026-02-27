// ==================== src/app/courses/page.tsx ====================
'use client';

import { useCourses } from '@/hooks/useCourses';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { LoadingSpinner } from '@/components/layout/LoadingSpinner';
import Link from 'next/link';
import { Clock, Users, BookOpen, MapPin } from 'lucide-react';

export default function CoursesPage() {
  const { courses, isLoading } = useCourses();

  if (isLoading) {
    return <LoadingSpinner />;
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <div className="bg-white shadow-sm border-b">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          <h1 className="text-3xl font-bold text-gray-900">Catalogue de Cours</h1>
          <p className="text-gray-600 mt-2">
            Découvrez nos programmes et formations disponibles
          </p>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Filters */}
        <div className="mb-6 flex flex-wrap gap-4">
          <button className="px-4 py-2 bg-primary-100 text-primary-700 rounded-lg font-medium">
            Tous les cours
          </button>
          <button className="px-4 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200">
            Licence
          </button>
          <button className="px-4 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200">
            Master
          </button>
          <button className="px-4 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200">
            Doctorat
          </button>
        </div>

        {/* Courses Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {courses.map((course) => (
            <Card key={course.id} className="hover:shadow-lg transition-shadow cursor-pointer">
              <Link href={`/courses/${course.id}`}>
                {/* Course Image */}
                <div className="h-40 bg-gradient-to-r from-primary-500 to-primary-600 rounded-t-lg flex items-center justify-center">
                  <BookOpen className="text-white" size={48} />
                </div>

                <div className="p-6">
                  {/* Title */}
                  <h3 className="text-xl font-semibold text-gray-900 mb-2">
                    {course.courseName}
                  </h3>

                  {/* Code */}
                  <p className="text-sm text-gray-500 mb-3">{course.courseCode}</p>

                  {/* Description */}
                  <p className="text-gray-600 text-sm mb-4 line-clamp-2">
                    {course.description}
                  </p>

                  {/* Info Grid */}
                  <div className="grid grid-cols-2 gap-3 mb-4">
                    <div className="flex items-center text-sm text-gray-600">
                      <Clock size={16} className="mr-1" />
                      {course.durationMonths} mois
                    </div>
                    <div className="flex items-center text-sm text-gray-600">
                      <Users size={16} className="mr-1" />
                      {course.availableSeats} places
                    </div>
                    <div className="flex items-center text-sm text-gray-600">
                      <MapPin size={16} className="mr-1" />
                      {course.language}
                    </div>
                    <div className="flex items-center text-sm text-gray-600">
                      <BookOpen size={16} className="mr-1" />
                      {course.level}
                    </div>
                  </div>

                  {/* Price & Status */}
                  <div className="flex justify-between items-center pt-4 border-t">
                    <div>
                      <p className="text-2xl font-bold text-gray-900">
                        {course.tuitionFees.toLocaleString()} {course.currency}
                      </p>
                      <p className="text-xs text-gray-500">Frais de scolarité</p>
                    </div>
                    <Badge variant={course.isFull ? 'danger' : 'success'}>
                      {course.isFull ? 'Complet' : 'Ouvert'}
                    </Badge>
                  </div>

                  {/* CTA */}
                  <button className="w-full mt-4 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors">
                    Voir les détails
                  </button>
                </div>
              </Link>
            </Card>
          ))}
        </div>

        {courses.length === 0 && (
          <div className="text-center py-12">
            <BookOpen className="mx-auto text-gray-400 mb-4" size={64} />
            <p className="text-xl text-gray-600">Aucun cours disponible pour le moment</p>
          </div>
        )}
      </div>
    </div>
  );
}
